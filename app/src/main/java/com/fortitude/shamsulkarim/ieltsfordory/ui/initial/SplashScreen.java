package com.fortitude.shamsulkarim.ieltsfordory.ui.initial;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.initializer.DatabaseInitializer;
import com.fortitude.shamsulkarim.ieltsfordory.data.initializer.TaskListener;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.utils.DatabaseChecker;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.github.ybq.android.spinkit.sprite.Sprite;
import com.github.ybq.android.spinkit.style.ThreeBounce;

public class SplashScreen extends AppCompatActivity {

    private TextView progressText;
    private AppPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_splash_screen);
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);
        Window window = getWindow();
        Drawable background = ContextCompat.getDrawable(this, R.drawable.gradient);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getColor(android.R.color.transparent));
        window.setNavigationBarColor(getColor(android.R.color.transparent));
        window.setBackgroundDrawable(background);

        progressText = findViewById(R.id.textView20);
        applyBottomInset(progressText);

        initialize();

        Handler handler = new Handler();
        handler.postDelayed(this::initializeOrMainActivity, 1000L);
    }

    private void applyBottomInset(View statusText) {
        final int baseBottomMargin = ((ViewGroup.MarginLayoutParams) statusText.getLayoutParams()).bottomMargin;
        View root = statusText.getRootView();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            applyNavigationMargin(statusText, baseBottomMargin, insets);
            return insets;
        });
        WindowInsetsCompat current = ViewCompat.getRootWindowInsets(root);
        if (current != null) {
            applyNavigationMargin(statusText, baseBottomMargin, current);
        }
        ViewCompat.requestApplyInsets(root);
        statusText.post(() -> {
            WindowInsetsCompat later = ViewCompat.getRootWindowInsets(statusText);
            if (later != null) {
                applyNavigationMargin(statusText, baseBottomMargin, later);
            }
        });
    }

    private void applyNavigationMargin(View statusText, int baseBottomMargin, WindowInsetsCompat insets) {
        // Splash hides the navigation bar, so visible navigation insets can be 0
        // while the gesture pill is still drawn.
        int bottom = insets.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.navigationBars()).bottom;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) statusText.getLayoutParams();
        int target = baseBottomMargin + bottom;
        if (params.bottomMargin != target) {
            params.bottomMargin = target;
            statusText.setLayoutParams(params);
        }
    }

    private void initializeOrMainActivity() {
        createDatabase();
    }

    private void createDatabase() {
        DatabaseInitializer dbInitializer = new DatabaseInitializer(this, new TaskListener() {
            @Override
            public void onComplete() {
                DatabaseChecker checker = new DatabaseChecker(SplashScreen.this);
                if (checker.isDatabaseLoaded()) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    finish();
                } else {
                    onFailed();
                }
            }

            @Override
            public void onProgress() {
                progressText.setText("We are preparing the app...");
            }

            @Override
            public void onFailed() {
                String message = getString(R.string.database_loading_failed);
                progressText.setText(message);
                Toast.makeText(SplashScreen.this, message, Toast.LENGTH_SHORT).show();
            }
        });
        dbInitializer.execute();
    }

    private void initialize() {
        prefs = AppPreferences.get(this);
        AppPreferences.migrateLegacy(this);

        if (!prefs.contains(AppPreferences.KEY_WORDS_PER_SESSION)) {
            prefs.setInt(AppPreferences.KEY_WORDS_PER_SESSION, 3);
        }
        if (!prefs.contains(AppPreferences.KEY_REPEATATION_PER_SESSION)) {
            prefs.setInt(AppPreferences.KEY_REPEATATION_PER_SESSION, 3);
        }
        // Default Dark themes
        setupAppTheme();

        ProgressBar progressBar = findViewById(R.id.spin_splash_screen);
        Sprite doubleBounce = new ThreeBounce();
        progressBar.setIndeterminateDrawable(doubleBounce);

        prefs.setString(AppPreferences.KEY_ADV_FAV, "");
        prefs.setString(AppPreferences.KEY_ADV_LEARNED, "0");
        prefs.setString(AppPreferences.KEY_BEG_FAV, "");
        prefs.setString(AppPreferences.KEY_BEG_LEARNED, "0");
        prefs.setString(AppPreferences.KEY_INT_FAV, "");
        prefs.setString(AppPreferences.KEY_INT_LEARNED, "0");

        if (!prefs.contains(AppPreferences.KEY_SKIP)) {
            prefs.setBool(AppPreferences.KEY_SKIP, false);
        }

        if (!prefs.contains(AppPreferences.KEY_FAVORITE_COUNT_PROFILE)) {
            prefs.setInt(AppPreferences.KEY_FAVORITE_COUNT_PROFILE, 0);
        }

        setupDefaultVocabulary();
        setupDefaultLanguage();
    }

    // Default settings
    private void setupAppTheme() {
        if (!prefs.contains(AppPreferences.KEY_DARK_MODE)) {
            prefs.setDarkMode(0);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            int darkMode = prefs.getDarkMode();

            switch (darkMode) {
                case 1:
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    break;
                case 2:
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    break;
                default:
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        }
    }

    private void setupDefaultVocabulary() {
        if (!prefs.contains(AppPreferences.KEY_HOME)) {
            prefs.setIELTSActive(true);
            prefs.setTOEFLActive(true);
            prefs.setSATActive(true);
            prefs.setGREActive(true);
        }
    }

    private void setupDefaultLanguage() {
        if (!prefs.contains(AppPreferences.KEY_HOME)) {
            prefs.setSecondLanguage("english");
        }
    }
}
