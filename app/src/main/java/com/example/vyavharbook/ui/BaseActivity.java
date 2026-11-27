package com.errorlab.vyavharbook.ui;

import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/** Shared system bar and IME inset handling for the XML based screens. */
public abstract class BaseActivity extends AppCompatActivity {
    public static final String PREFS_UI = "vyavhar_book_ui";
    public static final String KEY_THEME_MODE = "theme_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int mode = getSharedPreferences(PREFS_UI, MODE_PRIVATE)
                .getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        applyWindowInsets(view);
    }

    private void applyWindowInsets(View root) {
        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(true);

        View appBar = root instanceof ViewGroup && ((ViewGroup) root).getChildCount() > 0
                ? ((ViewGroup) root).getChildAt(0)
                : null;
        int rootLeft = root.getPaddingLeft();
        int rootTop = root.getPaddingTop();
        int rootRight = root.getPaddingRight();
        int rootBottom = root.getPaddingBottom();
        int appBarLeft = appBar != null ? appBar.getPaddingLeft() : 0;
        int appBarTop = appBar != null ? appBar.getPaddingTop() : 0;
        int appBarRight = appBar != null ? appBar.getPaddingRight() : 0;
        int appBarBottom = appBar != null ? appBar.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets safeInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            Insets imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime());

            View bottomNavigation = findViewById(com.errorlab.vyavharbook.R.id.bottomNavigation);
            if (bottomNavigation != null) {
                boolean imeVisible = windowInsets.isVisible(WindowInsetsCompat.Type.ime());
                bottomNavigation.setVisibility(imeVisible ? View.GONE : View.VISIBLE);
            }

            view.setPadding(
                    rootLeft + safeInsets.left,
                    rootTop,
                    rootRight + safeInsets.right,
                    rootBottom + Math.max(safeInsets.bottom, imeInsets.bottom));

            if (appBar != null) {
                appBar.setPadding(
                        appBarLeft,
                        appBarTop + safeInsets.top,
                        appBarRight,
                        appBarBottom);
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
