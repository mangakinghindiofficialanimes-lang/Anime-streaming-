const enc = new TextEncoder();
const json = (data, status = 200) => new Response(JSON.stringify(data), {
  status,
  headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" }
});
const random = (n = 32) => crypto.getRandomValues(new Uint8Array(n));
const b64url = bytes => btoa(String.fromCharCode(...new Uint8Array(bytes)))
  .replaceAll("+", "-").replaceAll("/", "_").replace(/=+$/g, "");
const fromB64url = value => {
  const s = value.replaceAll("-", "+").replaceAll("_", "/");
  const padded = s + "=".repeat((4 - s.length % 4) % 4);
  return Uint8Array.from(atob(padded), c => c.charCodeAt(0));
};
const sha256 = async value => {
  const digest = await crypto.subtle.digest("SHA-256", typeof value === "string" ? enc.encode(value) : value);
  return [...new Uint8Array(digest)].map(x => x.toString(16).padStart(2, "0")).join("");
};
const expires = seconds => new Date(Date.now() + seconds * 1000).toISOString().replace("T", " ").slice(0, 19);
async function throttle(env, bucket, max = 30, windowSeconds = 900) {\n  const now = Math.floor(Date.now() / 1000);\n  const row = await env.DB.prepare("SELECT hits,window_started_at,blocked_until FROM auth_rate_limits WHERE bucket=?").bind(bucket).first();\n  if (row?.blocked_until > now) return false;\n  if (!row || now - row.window_started_at >= windowSeconds) {\n    await env.DB.prepare("INSERT INTO auth_rate_limits(bucket,hits,window_started_at,blocked_until) VALUES(?,1,?,0) ON CONFLICT(bucket) DO UPDATE SET hits=1,window_started_at=excluded.window_started_at,blocked_until=0").bind(bucket, now).run();\n    return true;\n  }\n  const hits = row.hits + 1;\n  await env.DB.prepare("UPDATE auth_rate_limits SET hits=?,blocked_until=? WHERE bucket=?").bind(hits, hits > max ? now + windowSeconds : 0, bucket).run();\n  return hits <= max;\n}\nasync function signedInUser(req, env) {
  const token = (req.headers.get("cookie") || "").split(";").map(x => x.trim())
    .find(x => x.startsWith("kw_session="))?.slice(11) || "";
  if (!token) return null;
  const hash = await sha256(token);
  const user = await env.DB.prepare(
    "SELECT u.id,u.email,u.email_verified,u.disabled FROM sessions s JOIN users u ON u.id=s.user_id WHERE s.token_hash=? AND s.expires_at>datetime('now')"
  ).bind(hash).first();
  return user && !user.disabled && user.email_verified ? user : null;
}
function validP256Jwk(jwk) {
  return jwk && jwk.kty === "EC" && jwk.crv === "P-256" &&
    typeof jwk.x === "string" && typeof jwk.y === "string" &&
    !jwk.d && jwk.x.length <= 100 && jwk.y.length <= 100;
}
async function verifyDeviceSignature(jwk, signature, message) {
  try {
    const key = await crypto.subtle.importKey("jwk", jwk, { name: "ECDSA", namedCurve: "P-256" }, false, ["verify"]);
    return await crypto.subtle.verify(
      { name: "ECDSA", hash: "SHA-256" }, key, fromB64url(signature), enc.encode(message)
    );
  } catch { return false; }
}
async function hmacLicense(env, payload) {
  if (!env.DRM_LICENSE_SIGNING_KEY || env.DRM_LICENSE_SIGNING_KEY.length < 32) {
    throw new Error("DRM_LICENSE_SIGNING_KEY is not configured");
  }
  const key = await crypto.subtle.importKey(
    "raw", enc.encode(env.DRM_LICENSE_SIGNING_KEY), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]
  );
  const body = b64url(enc.encode(JSON.stringify(payload)));
  const sig = await crypto.subtle.sign("HMAC", key, enc.encode(body));
  return body + "." + b64url(sig);
}
export async function drmRoute(req, env) {
  const url = new URL(req.url), path = url.pathname, method = req.method;
  if (!path.startsWith("/api/drm/")) return null;
  const user = await signedInUser(req, env);
  if (!user) return json({ error: "Verified account authentication required" }, 401);

  if (path === "/api/drm/devices/enroll/challenge" && method === "POST") {
    const body = await req.json().catch(() => ({}));
    const jwk = body.publicJwk;
    if (!validP256Jwk(jwk)) return json({ error: "A public P-256 JWK is required; never send a private key" }, 400);
    const challengeId = crypto.randomUUID();
    const challenge = b64url(random(32));
    const label = String(body.label || "Kryzowatch device").trim().slice(0, 80) || "Kryzowatch device";
    await env.DB.prepare(
      "INSERT INTO drm_enrollment_challenges(id,user_id,public_jwk,device_label,challenge,expires_at) VALUES(?,?,?,?,?,?)"
    ).bind(challengeId, user.id, JSON.stringify(jwk), label, challenge, expires(300)).run();
    return json({ challengeId, challenge, algorithm: "ECDSA-P256-SHA256", expiresInSeconds: 300,
      signingMessage: "KRYZOWATCH-DEVICE-ENROLL\n" + challengeId + "\n" + challenge });
  }

  if (path === "/api/drm/devices/enroll/complete" && method === "POST") {
    const body = await req.json().catch(() => ({}));
    const challengeId = String(body.challengeId || ""), signature = String(body.signature || "");
    if (!challengeId || challengeId.length > 64 || !signature || signature.length > 256) {
      return json({ error: "Invalid enrollment proof" }, 400);
    }
    const row = await env.DB.prepare(
      "SELECT * FROM drm_enrollment_challenges WHERE id=? AND user_id=? AND expires_at>datetime('now')"
    ).bind(challengeId, user.id).first();
    if (!row) return json({ error: "Enrollment challenge expired or unavailable" }, 400);
    const message = "KRYZOWATCH-DEVICE-ENROLL\n" + row.id + "\n" + row.challenge;
    if (!await verifyDeviceSignature(JSON.parse(row.public_jwk), signature, message)) {
      return json({ error: "Device proof failed" }, 401);
    }
    const deviceId = crypto.randomUUID();
    await env.DB.batch([
      env.DB.prepare("INSERT INTO drm_devices(id,user_id,device_label,public_jwk,status,created_at) VALUES(?,?,?,?, 'active',datetime('now'))")
        .bind(deviceId, user.id, row.device_label, row.public_jwk),
      env.DB.prepare("DELETE FROM drm_enrollment_challenges WHERE id=?").bind(challengeId)
    ]);
    return json({ success: true, deviceId, status: "active", keyType: "ECDSA-P256",
      message: "Device registered. Keep its private key inside device secure storage." }, 201);
  }

  if (path === "/api/drm/devices" && method === "GET") {
    const rows = await env.DB.prepare(
      "SELECT id,device_label,status,created_at,revoked_at,last_seen_at FROM drm_devices WHERE user_id=? ORDER BY created_at DESC"
    ).bind(user.id).all();
    return json({ devices: rows.results || [] });
  }

  const revokeMatch = path.match(/^\/api\/drm\/devices\/([0-9a-f-]+)\/revoke$/i);
  if (revokeMatch && method === "POST") {
    const result = await env.DB.prepare(
      "UPDATE drm_devices SET status='revoked',revoked_at=datetime('now') WHERE id=? AND user_id=? AND status='active'"
    ).bind(revokeMatch[1], user.id).run();
    if (!result.meta?.changes) return json({ error: "Active device not found" }, 404);
    await env.DB.prepare("DELETE FROM drm_license_challenges WHERE device_id=?").bind(revokeMatch[1]).run();
    return json({ success: true, deviceId: revokeMatch[1], status: "revoked" });
  }

  if (path === "/api/drm/license/challenge" && method === "POST") {
    const body = await req.json().catch(() => ({}));
    const deviceId = String(body.deviceId || ""), contentId = String(body.contentId || "");
    if (!deviceId || deviceId.length > 64 || !contentId || contentId.length > 100) {
      return json({ error: "deviceId and contentId are required" }, 400);
    }
    const device = await env.DB.prepare(
      "SELECT id,status FROM drm_devices WHERE id=? AND user_id=?"
    ).bind(deviceId, user.id).first();
    if (!device) return json({ error: "Device not registered to this account", code: "DEVICE_UNKNOWN" }, 404);
    if (device.status !== "active") return json({ error: "This device is no longer authorized", code: "DEVICE_REVOKED" }, 403);
    const title = await env.DB.prepare("SELECT id FROM catalogue WHERE id=? AND published=1").bind(contentId).first();
    if (!title) return json({ error: "Content unavailable" }, 404);
    const challengeId = crypto.randomUUID(), challenge = b64url(random(32));
    await env.DB.prepare(
      "INSERT INTO drm_license_challenges(id,user_id,device_id,content_id,challenge,expires_at) VALUES(?,?,?,?,?,?)"
    ).bind(challengeId, user.id, deviceId, contentId, challenge, expires(120)).run();
    const signingMessage = ["KRYZOWATCH-PLAYBACK", challengeId, challenge, deviceId, contentId, user.id].join("\n");
    return json({ challengeId, challenge, deviceId, contentId, signingMessage,
      algorithm: "ECDSA-P256-SHA256", expiresInSeconds: 120 });
  }

  if (path === "/api/drm/license" && method === "POST") {
    const body = await req.json().catch(() => ({}));
    const challengeId = String(body.challengeId || ""), deviceId = String(body.deviceId || "");
    const signature = String(body.signature || "");
    if (!challengeId || !deviceId || !signature || signature.length > 256) {
      return json({ error: "Playback proof is incomplete" }, 400);
    }
    const row = await env.DB.prepare(
      "SELECT c.*,d.public_jwk,d.status FROM drm_license_challenges c JOIN drm_devices d ON d.id=c.device_id WHERE c.id=? AND c.user_id=? AND c.device_id=? AND c.expires_at>datetime('now')"
    ).bind(challengeId, user.id, deviceId).first();
    if (!row) return json({ error: "Playback challenge expired or unavailable" }, 400);
    if (row.status !== "active") return json({ error: "This device is no longer authorized", code: "DEVICE_REVOKED" }, 403);
    const title = await env.DB.prepare("SELECT id FROM catalogue WHERE id=? AND published=1").bind(row.content_id).first();
    if (!title) return json({ error: "Content unavailable" }, 404);
    const message = ["KRYZOWATCH-PLAYBACK", row.id, row.challenge, row.device_id, row.content_id, user.id].join("\n");
    if (!await verifyDeviceSignature(JSON.parse(row.public_jwk), signature, message)) {
      return json({ error: "Device signature invalid" }, 401);
    }
    await env.DB.prepare("DELETE FROM drm_license_challenges WHERE id=?").bind(challengeId).run();
    const now = Math.floor(Date.now() / 1000);
    const license = {
      version: 1, licenseId: crypto.randomUUID(), userId: user.id,
      deviceId, contentId: row.content_id, issuedAt: now, expiresAt: now + 300,
      permissions: { playback: true, offline: false },
      drmMode: "kryzowatch-device-bound-authorization"
    };
    let token;
    try { token = await hmacLicense(env, license); }
    catch { return json({ error: "DRM license signing is not configured" }, 503); }
    await env.DB.prepare("UPDATE drm_devices SET last_seen_at=datetime('now') WHERE id=?").bind(deviceId).run();
    return json({ success: true, license: token, licensePayload: license,
      licenseType: "signed-playback-authorization", contentKeyIncluded: false });
  }

  return json({ error: "DRM endpoint not found" }, 404);
}
