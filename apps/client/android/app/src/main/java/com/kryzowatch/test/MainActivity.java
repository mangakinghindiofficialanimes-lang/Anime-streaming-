package com.kryzowatch.test;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 11, 18);
    private static final int PANEL = Color.rgb(17, 21, 34);
    private static final int WHITE = Color.rgb(245, 246, 251);
    private static final int MUTED = Color.rgb(146, 153, 173);
    private static final int LIME = Color.rgb(181, 243, 107);
    // Public service endpoint: this is configuration, not an authentication secret.
    private static final String API_BASE = "https://kryzowatch-api.kryzowatch-stream.workers.dev";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText apiInput;
    private TextView status;
    private Button testButton;
    private Button drmKeyButton;
    private TextView drmKeyStatus;
    private SharedPreferences preferences;
    private EditText emailInput;
    private EditText passwordInput;
    private Button signInButton;
    private Button registerButton;
    private Button forgotPasswordButton;
    private Button resendVerificationButton;
    private TextView authStatus;
    private TextView dashboardStatus;
    private LinearLayout dashboardPanel;
    private LinearLayout securityPanel;
    private Button enrollButton;
    private EditText contentIdInput;
    private Button licenseButton;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        preferences = getSharedPreferences("kryzowatch_test", MODE_PRIVATE);
        buildScreen();
        handleVerificationIntent(getIntent());
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleVerificationIntent(intent);
    }

    private void handleVerificationIntent(android.content.Intent intent) {
        if (intent == null || intent.getData() == null) return;
        String token = intent.getData().getQueryParameter("token");
        if (token == null || token.length() != 64) return;
        String path = intent.getData().getPath();
        if ("/reset-password".equals(path)) {
            emailInput.setVisibility(View.GONE);
            registerButton.setVisibility(View.GONE);
            forgotPasswordButton.setVisibility(View.GONE);
            resendVerificationButton.setVisibility(View.GONE);
            passwordInput.setText("");
            passwordInput.setHint("New password (12–128 characters)");
            signInButton.setText("RESET PASSWORD");
            signInButton.setOnClickListener(v -> resetPassword(token));
            authStatus.setText("Choose a new password to finish resetting your account.");
            return;
        }
        if (!"/verify-email".equals(path)) return;
        executor.execute(() -> {
            String message;
            try {
                JSONObject result = apiPost("/api/auth/verify-email", new JSONObject().put("token", token));
                message = result.optInt("_httpCode", 500) == 200 && result.optBoolean("emailVerified")
                        ? "Email verified successfully. You can now sign in."
                        : result.optString("error", "Verification link is invalid or expired.");
            } catch (Exception e) {
                message = "Could not verify email. Open the app while connected and try again.";
            }
            final String finalMessage = message;
            runOnUiThread(() -> authStatus.setText(finalMessage));
        });
    }

    private void resetPassword(String token) {
        final String password = passwordInput.getText().toString();
        if (password.length() < 12 || password.length() > 128) {
            authStatus.setText("Choose a password between 12 and 128 characters.");
            return;
        }
        signInButton.setEnabled(false);
        signInButton.setText("UPDATING...");
        executor.execute(() -> {
            String message;
            try {
                JSONObject result = apiPost("/api/auth/reset-password",
                        new JSONObject().put("token", token).put("password", password));
                message = result.optInt("_httpCode", 500) == 200
                        ? "Password updated. Reopen Kryzowatch and sign in."
                        : result.optString("error", "Password reset failed.");
            } catch (Exception e) { message = "Password reset failed. Check your connection."; }
            final String finalMessage = message;
            runOnUiThread(() -> {
                authStatus.setText(finalMessage);
                signInButton.setEnabled(true);
                signInButton.setText("RESET PASSWORD");
            });
        });
    }

    private GradientDrawable rounded(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(16));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(color);
        v.setTextSize(size);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(24), dp(22), dp(24));
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView kryzo = label("KRYZO", 25, WHITE, true);
        TextView watch = label("WATCH", 25, LIME, true);
        brand.addView(kryzo);
        brand.addView(watch, new LinearLayout.LayoutParams(-2, -2));
        TextView privateTag = label("PRIVATE TEST", 10, MUTED, true);
        LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(-2, -2);
        tagParams.leftMargin = dp(18);
        brand.addView(privateTag, tagParams);
        page.addView(brand);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(20), dp(28), dp(20), dp(28));
        hero.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, -2);
        heroParams.topMargin = dp(24);
        page.addView(hero, heroParams);

        TextView headline = label("Your next watch starts here.", 29, WHITE, true);
        headline.setGravity(Gravity.CENTER);
        hero.addView(headline);
        TextView subtitle = label("Kryzowatch Android test build", 14, LIME, true);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(12);
        hero.addView(subtitle, subParams);
        TextView notice = label("This is a private development build, not a public release.", 12, MUTED, false);
        notice.setGravity(Gravity.CENTER);
        notice.setPadding(0, dp(12), 0, 0);
        hero.addView(notice);

        TextView section = label("BACKEND CONNECTION", 11, LIME, true);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = dp(28);
        page.addView(section, sectionParams);
        section.setVisibility(View.GONE);

        TextView help = label("Enter your deployed Kryzowatch API HTTPS address. It will be saved on this device.", 13, MUTED, false);
        help.setPadding(0, dp(9), 0, dp(14));
        page.addView(help);
        help.setVisibility(View.GONE);

        apiInput = new EditText(this);
        apiInput.setSingleLine(true);
        apiInput.setTextColor(WHITE);
        apiInput.setHintTextColor(Color.rgb(114, 121, 141));
        apiInput.setTextSize(14);
        apiInput.setPadding(dp(15), dp(13), dp(15), dp(13));
        apiInput.setHint("https://your-kryzowatch-api.workers.dev");
        apiInput.setInputType( android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        apiInput.setText(API_BASE);
        apiInput.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        page.addView(apiInput, new LinearLayout.LayoutParams(-1, -2));
        apiInput.setVisibility(View.GONE);

        testButton = new Button(this);
        testButton.setText("TEST API CONNECTION");
        testButton.setTextColor(Color.rgb(17, 23, 11));
        testButton.setTextSize(13);
        testButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        testButton.setAllCaps(false);
        testButton.setBackground(rounded(LIME, 0));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, dp(52));
        buttonParams.topMargin = dp(16);
        page.addView(testButton, buttonParams);
        testButton.setVisibility(View.GONE);
        testButton.setOnClickListener(v -> checkApi());

        status = label("Enter your API address, then test the connection.", 13, WHITE, false);
        status.setPadding(dp(15), dp(16), dp(15), dp(16));
        status.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(16);
        page.addView(status, statusParams);
        status.setVisibility(View.GONE);
        TextView authSection = label("YOUR ACCOUNT", 11, LIME, true);
        LinearLayout.LayoutParams authSectionParams = new LinearLayout.LayoutParams(-1, -2);
        authSectionParams.topMargin = dp(26);
        page.addView(authSection, authSectionParams);

        LinearLayout authCard = new LinearLayout(this);
        authCard.setOrientation(LinearLayout.VERTICAL);
        authCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        authCard.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        LinearLayout.LayoutParams authCardParams = new LinearLayout.LayoutParams(-1, -2);
        authCardParams.topMargin = dp(12);
        page.addView(authCard, authCardParams);

        TextView authTitle = label("Sign in or create your account", 20, WHITE, true);
        authCard.addView(authTitle);
        TextView authSubtitle = label("One account keeps your watchlist and device access together.", 12, MUTED, false);
        LinearLayout.LayoutParams authSubtitleParams = new LinearLayout.LayoutParams(-1, -2);
        authSubtitleParams.topMargin = dp(6);
        authCard.addView(authSubtitle, authSubtitleParams);

        emailInput = new EditText(this);
        emailInput.setSingleLine(true);
        emailInput.setTextColor(WHITE);
        emailInput.setHintTextColor(Color.rgb(114, 121, 141));
        emailInput.setTextSize(14);
        emailInput.setPadding(dp(15), dp(13), dp(15), dp(13));
        emailInput.setHint("Verified account email");
        emailInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailInput.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        LinearLayout.LayoutParams emailParams = new LinearLayout.LayoutParams(-1, -2);
        emailParams.topMargin = dp(12);
        authCard.addView(emailInput, emailParams);

        passwordInput = new EditText(this);
        passwordInput.setSingleLine(true);
        passwordInput.setTextColor(WHITE);
        passwordInput.setHintTextColor(Color.rgb(114, 121, 141));
        passwordInput.setTextSize(14);
        passwordInput.setPadding(dp(15), dp(13), dp(15), dp(13));
        passwordInput.setHint("Password");
        passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        LinearLayout.LayoutParams passwordParams = new LinearLayout.LayoutParams(-1, -2);
        passwordParams.topMargin = dp(10);
        authCard.addView(passwordInput, passwordParams);

        signInButton = new Button(this);
        signInButton.setText("SIGN IN");
        signInButton.setTextColor(Color.rgb(17, 23, 11));
        signInButton.setTextSize(13);
        signInButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        signInButton.setAllCaps(false);
        signInButton.setBackground(rounded(LIME, 0));
        LinearLayout.LayoutParams signInParams = new LinearLayout.LayoutParams(-1, dp(50));
        signInParams.topMargin = dp(12);
        authCard.addView(signInButton, signInParams);
        signInButton.setOnClickListener(v -> signIn());

        registerButton = new Button(this);
        registerButton.setText("CREATE ACCOUNT");
        registerButton.setTextColor(WHITE);
        registerButton.setTextSize(13);
        registerButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        registerButton.setAllCaps(false);
        registerButton.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        LinearLayout.LayoutParams registerParams = new LinearLayout.LayoutParams(-1, dp(50));
        registerParams.topMargin = dp(8);
        authCard.addView(registerButton, registerParams);
        registerButton.setOnClickListener(v -> registerAccount());

        TextView passwordHint = label("Use 12–128 characters. New accounts must verify their email before sign-in.", 12, MUTED, false);
        passwordHint.setPadding(dp(3), dp(8), dp(3), dp(4));
        authCard.addView(passwordHint);

        forgotPasswordButton = new Button(this);
        forgotPasswordButton.setText("FORGOT PASSWORD");
        forgotPasswordButton.setAllCaps(false);
        forgotPasswordButton.setTextColor(WHITE);
        forgotPasswordButton.setTextSize(12);
        forgotPasswordButton.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        LinearLayout.LayoutParams forgotParams = new LinearLayout.LayoutParams(-1, dp(44));
        forgotParams.topMargin = dp(8);
        authCard.addView(forgotPasswordButton, forgotParams);
        forgotPasswordButton.setOnClickListener(v -> requestPasswordReset());

        resendVerificationButton = new Button(this);
        resendVerificationButton.setText("RESEND VERIFICATION EMAIL");
        resendVerificationButton.setAllCaps(false);
        resendVerificationButton.setTextColor(WHITE);
        resendVerificationButton.setTextSize(12);
        resendVerificationButton.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        LinearLayout.LayoutParams resendParams = new LinearLayout.LayoutParams(-1, dp(44));
        resendParams.topMargin = dp(7);
        authCard.addView(resendVerificationButton, resendParams);
        resendVerificationButton.setOnClickListener(v -> resendVerification());

        authStatus = label(preferences.getString("auth_status", "Sign in with a verified account to enrol this device."), 13, WHITE, false);
        authStatus.setPadding(dp(15), dp(14), dp(15), dp(14));
        authStatus.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        LinearLayout.LayoutParams authStatusParams = new LinearLayout.LayoutParams(-1, -2);
        authStatusParams.topMargin = dp(10);
        authCard.addView(authStatus, authStatusParams);

        dashboardPanel = new LinearLayout(this);
        dashboardPanel.setOrientation(LinearLayout.VERTICAL);
        dashboardPanel.setPadding(dp(16), dp(16), dp(16), dp(16));
        dashboardPanel.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        dashboardPanel.setVisibility(View.GONE);
        LinearLayout.LayoutParams dashboardParams = new LinearLayout.LayoutParams(-1, -2);
        dashboardParams.topMargin = dp(14);
        page.addView(dashboardPanel, dashboardParams);
        dashboardPanel.addView(label("YOUR KRYZOWATCH", 12, LIME, true));
        dashboardStatus = label("Loading your account…", 13, WHITE, false);
        dashboardStatus.setPadding(0, dp(10), 0, 0);
        dashboardPanel.addView(dashboardStatus);

        securityPanel = new LinearLayout(this);
        securityPanel.setOrientation(LinearLayout.VERTICAL);
        securityPanel.setVisibility(View.GONE);
        LinearLayout.LayoutParams securityPanelParams = new LinearLayout.LayoutParams(-1, -2);
        securityPanelParams.topMargin = dp(18);
        page.addView(securityPanel, securityPanelParams);

        TextView drmSection = label("DEVICE SECURITY", 11, LIME, true);
        LinearLayout.LayoutParams drmSectionParams = new LinearLayout.LayoutParams(-1, -2);
        drmSectionParams.topMargin = dp(26);
        securityPanel.addView(drmSection, drmSectionParams);

        TextView drmHelp = label("Create this phone's unique P-256 DRM identity. Its private key stays inside Android Keystore.", 13, MUTED, false);
        drmHelp.setPadding(0, dp(9), 0, dp(14));
        securityPanel.addView(drmHelp);

        drmKeyButton = new Button(this);
        drmKeyButton.setText("CREATE / CHECK DEVICE KEY");
        drmKeyButton.setTextColor(Color.rgb(17, 23, 11));
        drmKeyButton.setTextSize(13);
        drmKeyButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        drmKeyButton.setAllCaps(false);
        drmKeyButton.setBackground(rounded(LIME, 0));
        securityPanel.addView(drmKeyButton, new LinearLayout.LayoutParams(-1, dp(52)));
        drmKeyStatus = label("No device key checked yet.", 13, WHITE, false);
        drmKeyStatus.setPadding(dp(15), dp(16), dp(15), dp(16));
        drmKeyStatus.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        LinearLayout.LayoutParams drmStatusParams = new LinearLayout.LayoutParams(-1, -2);
        drmStatusParams.topMargin = dp(12);
        securityPanel.addView(drmKeyStatus, drmStatusParams);
        drmKeyButton.setOnClickListener(v -> createOrCheckDeviceKey());

        enrollButton = new Button(this);
        enrollButton.setText("ENROL THIS DEVICE");
        enrollButton.setTextColor(Color.rgb(17, 23, 11));
        enrollButton.setTextSize(13);
        enrollButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        enrollButton.setAllCaps(false);
        enrollButton.setBackground(rounded(LIME, 0));
        LinearLayout.LayoutParams enrollParams = new LinearLayout.LayoutParams(-1, dp(52));
        enrollParams.topMargin = dp(12);
        securityPanel.addView(enrollButton, enrollParams);
        enrollButton.setOnClickListener(v -> enrollDevice());

        TextView licenseSection = label("PROTECTED CONTENT LICENCE TEST", 11, LIME, true);
        LinearLayout.LayoutParams licenseSectionParams = new LinearLayout.LayoutParams(-1, -2);
        licenseSectionParams.topMargin = dp(26);
        securityPanel.addView(licenseSection, licenseSectionParams);
        TextView licenseHelp = label("Enter a published catalogue content ID to test device-bound licence issuance. This test does not play or decrypt video.", 13, MUTED, false);
        licenseHelp.setPadding(0, dp(9), 0, dp(14));
        securityPanel.addView(licenseHelp);

        contentIdInput = new EditText(this);
        contentIdInput.setSingleLine(true);
        contentIdInput.setTextColor(WHITE);
        contentIdInput.setHintTextColor(Color.rgb(114, 121, 141));
        contentIdInput.setTextSize(14);
        contentIdInput.setPadding(dp(15), dp(13), dp(15), dp(13));
        contentIdInput.setHint("Published catalogue content ID");
        contentIdInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        contentIdInput.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        securityPanel.addView(contentIdInput, new LinearLayout.LayoutParams(-1, -2));

        licenseButton = new Button(this);
        licenseButton.setText("REQUEST TEST LICENCE");
        licenseButton.setTextColor(Color.rgb(17, 23, 11));
        licenseButton.setTextSize(13);
        licenseButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        licenseButton.setAllCaps(false);
        licenseButton.setBackground(rounded(LIME, 0));
        LinearLayout.LayoutParams licenseButtonParams = new LinearLayout.LayoutParams(-1, dp(52));
        licenseButtonParams.topMargin = dp(12);
        securityPanel.addView(licenseButton, licenseButtonParams);
        licenseButton.setOnClickListener(v -> requestTestLicense());

        TextView footer = label("TEST BUILD  •  NO PUBLIC DISTRIBUTION", 10, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(28);
        page.addView(footer, footerParams);
    }

    private void checkApi() {
        final String base = API_BASE;
        if (base.isEmpty()) {
            status.setText("Set the API address first.");
            return;
        }
        try {
            URL parsed = new URL(base);
            if (!"https".equalsIgnoreCase(parsed.getProtocol()) || parsed.getHost().isEmpty()) {
                status.setText("Please enter a valid HTTPS API address.");
                return;
            }
        } catch (Exception e) {
            status.setText("Please enter a valid HTTPS API address.");
            return;
        }

        preferences.edit().putString("api_base", base).apply();
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(apiInput.getWindowToken(), 0);
        testButton.setEnabled(false);
        testButton.setText("CHECKING...");
        status.setText("Connecting to your API…");

        executor.execute(() -> {
            String result;
            HttpURLConnection connection = null;
            try {
                URL url = new URL(base + "/api/health");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestProperty("Accept", "application/json");
                int code = connection.getResponseCode();
                StringBuilder response = new StringBuilder();
                if (code >= 200 && code < 400) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                        String line;
                        while ((line = reader.readLine()) != null) response.append(line);
                    }
                }
                String body = response.toString();
                if (code == 200 && body.contains("\"ok\":true")) {
                    result = "Connected — Kryzowatch API is responding.";
                } else {
                    result = "API responded, but health check failed (HTTP " + code + ").";
                }
            } catch (Exception e) {
                result = "Connection failed. Check the API address and your internet, then retry.";
            } finally {
                if (connection != null) connection.disconnect();
            }
            final String message = result;
            runOnUiThread(() -> {
                status.setText(message);
                testButton.setEnabled(true);
                testButton.setText("TEST API CONNECTION");
            });
        });
    }


    private JSONObject apiPost(String path, JSONObject payload) throws Exception {
        String base = API_BASE;
        URL url = new URL(base + path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(12000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            String session = preferences.getString("session_cookie", "");
            if (!session.isEmpty()) connection.setRequestProperty("Cookie", "kw_session=" + session);
            byte[] bytes = payload.toString().getBytes("UTF-8");
            try (java.io.OutputStream output = connection.getOutputStream()) { output.write(bytes); }
            int code = connection.getResponseCode();
            java.io.InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            StringBuilder response = new StringBuilder();
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                }
            }
            JSONObject result = new JSONObject(response.length() == 0 ? "{}" : response.toString());
            result.put("_httpCode", code);
            String setCookie = connection.getHeaderField("Set-Cookie");
            if (setCookie != null) result.put("_setCookie", setCookie);
            return result;
        } finally {
            connection.disconnect();
        }
    }

    private JSONObject apiGet(String path) throws Exception {
        String base = API_BASE;
        HttpURLConnection connection = (HttpURLConnection) new URL(base + path).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(12000);
            connection.setRequestProperty("Accept", "application/json");
            String session = preferences.getString("session_cookie", "");
            if (!session.isEmpty()) connection.setRequestProperty("Cookie", "kw_session=" + session);
            int code = connection.getResponseCode();
            java.io.InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            StringBuilder response = new StringBuilder();
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                }
            }
            JSONObject result = new JSONObject(response.length() == 0 ? "{}" : response.toString());
            result.put("_httpCode", code);
            return result;
        } finally {
            connection.disconnect();
        }
    }

    private String loadAccountAfterLogin() {
        try {
            JSONObject me = apiGet("/api/auth/me");
            if (me.optInt("_httpCode", 500) != 200 || me.isNull("user")) {
                throw new IllegalStateException("Session could not be verified.");
            }
            JSONObject user = me.getJSONObject("user");
            JSONObject catalogue = apiGet("/api/catalogue");
            JSONObject watchlist = apiGet("/api/me/watchlist");
            if (catalogue.optInt("_httpCode", 500) != 200 || watchlist.optInt("_httpCode", 500) != 200) {
                throw new IllegalStateException("Account loaded, but catalogue or watchlist could not be fetched.");
            }
            int titles = catalogue.optJSONArray("items") == null ? 0 : catalogue.getJSONArray("items").length();
            int saved = watchlist.optJSONArray("items") == null ? 0 : watchlist.getJSONArray("items").length();
            String deviceMessage;
            try {
                String existing = preferences.getString("drm_device_id", "");
                if (existing.isEmpty()) {
                    JSONObject jwk = DeviceKeyStore.getOrCreatePublicJwk(this);
                    JSONObject challenge = apiPost("/api/drm/devices/enroll/challenge",
                            new JSONObject().put("publicJwk", jwk)
                                    .put("label", android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL));
                    if (challenge.optInt("_httpCode", 500) != 200) {
                        throw new IllegalStateException(challenge.optString("error", "Device challenge failed"));
                    }
                    String signature = DeviceKeyStore.sign(this, challenge.getString("signingMessage"));
                    JSONObject complete = apiPost("/api/drm/devices/enroll/complete",
                            new JSONObject().put("challengeId", challenge.getString("challengeId"))
                                    .put("signature", signature));
                    if (complete.optInt("_httpCode", 500) != 201 || !complete.optBoolean("success")) {
                        throw new IllegalStateException(complete.optString("error", "Device enrolment failed"));
                    }
                    existing = complete.getString("deviceId");
                    preferences.edit().putString("drm_device_id", existing).apply();
                }
                deviceMessage = "Device security: enrolled";
            } catch (Exception deviceError) {
                deviceMessage = "Device security: " + (deviceError.getMessage() == null ? "setup pending" : deviceError.getMessage());
            }
            return "Signed in as " + user.optString("email") + "\n"
                    + "Account: " + user.optString("role", "user") + "\n"
                    + "Catalogue loaded: " + titles + " titles\n"
                    + "Watchlist loaded: " + saved + " saved titles\n"
                    + deviceMessage + "\n\n"
                    + "Your account data is loaded automatically after sign-in. Video playback is not available in this test build yet.";
        } catch (Exception e) {
            return "Signed in, but automatic loading needs attention: "
                    + (e.getMessage() == null ? "Please retry." : e.getMessage());
        }
    }

    private void requestPasswordReset() {
        final String email = emailInput.getText().toString().trim();
        if (email.isEmpty()) { authStatus.setText("Enter your account email first."); return; }
        forgotPasswordButton.setEnabled(false);
        executor.execute(() -> {
            String message;
            try {
                JSONObject result = apiPost("/api/auth/forgot-password", new JSONObject().put("email", email));
                message = result.optInt("_httpCode", 500) == 200
                        ? "If the account exists, password reset instructions will be sent to " + email + "."
                        : result.optString("error", "Could not request password reset.");
            } catch (Exception e) { message = "Password reset request failed. Check your connection."; }
            final String finalMessage = message;
            runOnUiThread(() -> { authStatus.setText(finalMessage); forgotPasswordButton.setEnabled(true); });
        });
    }

    private void resendVerification() {
        final String email = emailInput.getText().toString().trim();
        if (email.isEmpty()) { authStatus.setText("Enter your account email first."); return; }
        resendVerificationButton.setEnabled(false);
        executor.execute(() -> {
            String message;
            try {
                JSONObject result = apiPost("/api/auth/resend-verification", new JSONObject().put("email", email));
                message = result.optInt("_httpCode", 500) == 200
                        ? "If this account needs verification, a new email will be sent to " + email + "."
                        : result.optString("error", "Could not request another verification email.");
            } catch (Exception e) { message = "Verification request failed. Check your connection."; }
            final String finalMessage = message;
            runOnUiThread(() -> { authStatus.setText(finalMessage); resendVerificationButton.setEnabled(true); });
        });
    }

    private void registerAccount() {
        final String email = emailInput.getText().toString().trim();
        final String password = passwordInput.getText().toString();
        if (email.isEmpty() || password.length() < 12 || password.length() > 128) {
            authStatus.setText("Enter a valid email and a password between 12 and 128 characters.");
            return;
        }
        registerButton.setEnabled(false);
        registerButton.setText("CREATING ACCOUNT...");
        authStatus.setText("Creating your account and requesting email verification...");
        executor.execute(() -> {
            String message;
            try {
                JSONObject result = apiPost("/api/auth/register",
                        new JSONObject().put("email", email).put("password", password));
                int code = result.optInt("_httpCode", 500);
                if (code == 201 && result.optBoolean("success")) {
                    message = result.optBoolean("emailSent")
                            ? "Account created. Check " + email + " for the verification link. Verify your email before signing in."
                            : "Account created, but the verification email was not sent. Email delivery needs server configuration. Do not try to register again; ask the administrator to check email settings.";
                } else {
                    message = result.optString("error", "Account creation failed.");
                }
            } catch (Exception e) {
                message = "Registration could not complete. Check your internet connection and try again.";
            }
            final String finalMessage = message;
            runOnUiThread(() -> {
                authStatus.setText(finalMessage);
                registerButton.setEnabled(true);
                registerButton.setText("CREATE ACCOUNT");
            });
        });
    }

    private void signIn() {
        final String email = emailInput.getText().toString().trim();
        final String password = passwordInput.getText().toString();
        signInButton.setEnabled(false);
        signInButton.setText("SIGNING IN...");
        authStatus.setText("Checking account...");
        executor.execute(() -> {
            String message;
            try {
                JSONObject body = new JSONObject()
                        .put("email", email)
                        .put("password", password);
                JSONObject result = apiPost("/api/auth/login", body);
                int code = result.optInt("_httpCode", 500);
                if (code == 200 && result.optBoolean("success")) {
                    String cookie = result.optString("_setCookie", "");
                    String marker = "kw_session=";
                    int start = cookie.indexOf(marker);
                    int end = start < 0 ? -1 : cookie.indexOf(';', start);
                    if (start < 0) throw new IllegalStateException("Session cookie missing");
                    String token = cookie.substring(start + marker.length(), end < 0 ? cookie.length() : end);
                    preferences.edit().putString("session_cookie", token).putString("auth_status", "Signed in.").apply();
                    final String accountSummary = loadAccountAfterLogin();
                    runOnUiThread(() -> {
                        dashboardStatus.setText(accountSummary);
                        dashboardPanel.setVisibility(View.VISIBLE);
                        securityPanel.setVisibility(View.VISIBLE);
                    });
                    message = "Sign-in complete. Account, catalogue and watchlist loading started automatically.";
                } else if ("EMAIL_NOT_VERIFIED".equals(result.optString("code"))) {
                    message = "Verify your email address before signing in.";
                } else {
                    message = result.optString("error", "Sign-in failed.");
                }
            } catch (Exception e) {
                message = "Sign-in could not complete. Check the API address and connection.";
            }
            final String finalMessage = message;
            runOnUiThread(() -> {
                authStatus.setText(finalMessage);
                signInButton.setEnabled(true);
                signInButton.setText("SIGN IN");
            });
        });
    }

    private void enrollDevice() {
        if (preferences.getString("session_cookie", "").isEmpty()) {
            authStatus.setText("Sign in with your verified account first.");
            return;
        }
        enrollButton.setEnabled(false);
        enrollButton.setText("ENROLLING...");
        drmKeyStatus.setText("Requesting a one-time enrolment challenge...");
        executor.execute(() -> {
            String message;
            try {
                JSONObject jwk = DeviceKeyStore.getOrCreatePublicJwk(this);
                JSONObject challengeRequest = new JSONObject()
                        .put("publicJwk", jwk)
                        .put("label", android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);
                JSONObject challenge = apiPost("/api/drm/devices/enroll/challenge", challengeRequest);
                if (challenge.optInt("_httpCode", 500) != 200) {
                    throw new IllegalStateException(challenge.optString("error", "Challenge request failed"));
                }
                String challengeId = challenge.getString("challengeId");
                String signature = DeviceKeyStore.sign(this, challenge.getString("signingMessage"));
                JSONObject complete = apiPost("/api/drm/devices/enroll/complete",
                        new JSONObject().put("challengeId", challengeId).put("signature", signature));
                if (complete.optInt("_httpCode", 500) != 201 || !complete.optBoolean("success")) {
                    throw new IllegalStateException(complete.optString("error", "Device enrolment failed"));
                }
                String deviceId = complete.getString("deviceId");
                preferences.edit().putString("drm_device_id", deviceId).apply();
                message = "Device enrolled. ID: " + deviceId;
            } catch (Exception e) {
                message = e.getMessage() == null ? "Device enrolment failed." : e.getMessage();
            }
            final String finalMessage = message;
            runOnUiThread(() -> {
                drmKeyStatus.setText(finalMessage);
                enrollButton.setEnabled(true);
                enrollButton.setText("ENROL THIS DEVICE");
            });
        });
    }

    private void requestTestLicense() {
        final String deviceId = preferences.getString("drm_device_id", "");
        final String contentId = contentIdInput.getText().toString().trim();
        if (preferences.getString("session_cookie", "").isEmpty()) {
            drmKeyStatus.setText("Sign in before requesting a licence.");
            return;
        }
        if (deviceId.isEmpty()) {
            drmKeyStatus.setText("Enrol this device before requesting a licence.");
            return;
        }
        if (contentId.isEmpty() || contentId.length() > 100) {
            drmKeyStatus.setText("Enter a valid published catalogue content ID.");
            return;
        }
        licenseButton.setEnabled(false);
        licenseButton.setText("REQUESTING...");
        drmKeyStatus.setText("Requesting a one-time playback challenge...");
        executor.execute(() -> {
            String message;
            try {
                JSONObject challenge = apiPost("/api/drm/license/challenge",
                        new JSONObject().put("deviceId", deviceId).put("contentId", contentId));
                if (challenge.optInt("_httpCode", 500) != 200) {
                    throw new IllegalStateException(challenge.optString("error", "Licence challenge failed"));
                }
                String signature = DeviceKeyStore.sign(this, challenge.getString("signingMessage"));
                JSONObject response = apiPost("/api/drm/license",
                        new JSONObject().put("challengeId", challenge.getString("challengeId"))
                                .put("deviceId", deviceId).put("signature", signature));
                if (response.optInt("_httpCode", 500) != 200 || !response.optBoolean("success")) {
                    throw new IllegalStateException(response.optString("error", "Licence request failed"));
                }
                JSONObject payload = response.optJSONObject("licensePayload");
                if (payload == null || !payload.has("contentKey")) {
                    throw new IllegalStateException("Server returned an incomplete licence.");
                }
                // Keep the key only in this short-lived response object; never persist it or display it.
                message = "Test licence issued successfully.\nKey ID: " + response.optString("keyId")
                        + "\nExpires: " + payload.optLong("expiresAt")
                        + "\nNo video was played. Protected HLS packaging and player integration are still required.";
            } catch (Exception e) {
                message = e.getMessage() == null ? "Licence request failed." : e.getMessage();
            }
            final String result = message;
            runOnUiThread(() -> {
                drmKeyStatus.setText(result);
                licenseButton.setEnabled(true);
                licenseButton.setText("REQUEST TEST LICENCE");
            });
        });
    }

    private void createOrCheckDeviceKey() {
        drmKeyButton.setEnabled(false);
        drmKeyButton.setText("CHECKING...");
        drmKeyStatus.setText("Creating or checking this phone's secure key...");
        executor.execute(() -> {
            String message;
            try {
                DeviceKeyStore.getOrCreatePublicJwk(this);
                message = "Device key ready. Fingerprint: " + DeviceKeyStore.fingerprint(this)
                        + "\nPrivate key remains in Android Keystore. Sign in to enrol this device.";
            } catch (Exception e) {
                message = "Could not create the device key on this Android version.";
            }
            final String result = message;
            runOnUiThread(() -> {
                drmKeyStatus.setText(result);
                drmKeyButton.setEnabled(true);
                drmKeyButton.setText("CREATE / CHECK DEVICE KEY");
            });
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
