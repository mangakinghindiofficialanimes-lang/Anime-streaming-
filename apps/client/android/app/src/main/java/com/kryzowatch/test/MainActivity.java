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

public final class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 11, 18);
    private static final int PANEL = Color.rgb(17, 21, 34);
    private static final int WHITE = Color.rgb(245, 246, 251);
    private static final int MUTED = Color.rgb(146, 153, 173);
    private static final int LIME = Color.rgb(181, 243, 107);

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText apiInput;
    private TextView status;
    private Button testButton;\n    private Button drmKeyButton;\n    private TextView drmKeyStatus;
    private SharedPreferences preferences;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        preferences = getSharedPreferences("kryzowatch_test", MODE_PRIVATE);
        buildScreen();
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

        TextView help = label("Enter your deployed Kryzowatch API HTTPS address. It will be saved on this device.", 13, MUTED, false);
        help.setPadding(0, dp(9), 0, dp(14));
        page.addView(help);

        apiInput = new EditText(this);
        apiInput.setSingleLine(true);
        apiInput.setTextColor(WHITE);
        apiInput.setHintTextColor(Color.rgb(114, 121, 141));
        apiInput.setTextSize(14);
        apiInput.setPadding(dp(15), dp(13), dp(15), dp(13));
        apiInput.setHint("https://your-kryzowatch-api.workers.dev");
        apiInput.setInputType( android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        apiInput.setText(preferences.getString("api_base", ""));
        apiInput.setBackground(rounded(PANEL, Color.rgb(48, 56, 74)));
        page.addView(apiInput, new LinearLayout.LayoutParams(-1, -2));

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
        testButton.setOnClickListener(v -> checkApi());

        status = label("Enter your API address, then test the connection.", 13, WHITE, false);
        status.setPadding(dp(15), dp(16), dp(15), dp(16));
        status.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(16);
        page.addView(status, statusParams);
        TextView drmSection = label("DEVICE SECURITY", 11, LIME, true);
        LinearLayout.LayoutParams drmSectionParams = new LinearLayout.LayoutParams(-1, -2);
        drmSectionParams.topMargin = dp(26);
        page.addView(drmSection, drmSectionParams);

        TextView drmHelp = label("Create this phone's unique P-256 DRM identity. Its private key stays inside Android Keystore.", 13, MUTED, false);
        drmHelp.setPadding(0, dp(9), 0, dp(14));
        page.addView(drmHelp);

        drmKeyButton = new Button(this);
        drmKeyButton.setText("CREATE / CHECK DEVICE KEY");
        drmKeyButton.setTextColor(Color.rgb(17, 23, 11));
        drmKeyButton.setTextSize(13);
        drmKeyButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        drmKeyButton.setAllCaps(false);
        drmKeyButton.setBackground(rounded(LIME, 0));
        page.addView(drmKeyButton, new LinearLayout.LayoutParams(-1, dp(52)));
        drmKeyStatus = label("No device key checked yet.", 13, WHITE, false);
        drmKeyStatus.setPadding(dp(15), dp(16), dp(15), dp(16));
        drmKeyStatus.setBackground(rounded(PANEL, Color.rgb(37, 42, 58)));
        LinearLayout.LayoutParams drmStatusParams = new LinearLayout.LayoutParams(-1, -2);
        drmStatusParams.topMargin = dp(12);
        page.addView(drmKeyStatus, drmStatusParams);
        drmKeyButton.setOnClickListener(v -> createOrCheckDeviceKey());


        TextView footer = label("TEST BUILD  •  NO PUBLIC DISTRIBUTION", 10, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(28);
        page.addView(footer, footerParams);
    }

    private void checkApi() {
        final String base = apiInput.getText().toString().trim().replaceAll("/+$", "");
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

    private void createOrCheckDeviceKey() {
        drmKeyButton.setEnabled(false);
        drmKeyButton.setText("CHECKING...");
        drmKeyStatus.setText("Creating or checking this phone's secure key...");
        executor.execute(() -> {
            String message;
            try {
                DeviceKeyStore.getOrCreatePublicJwk(this);
                message = "Device key ready. Fingerprint: " + DeviceKeyStore.fingerprint(this)
                        + "\\nPrivate key remains in Android Keystore. Server enrollment will be connected after sign-in is added.";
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
