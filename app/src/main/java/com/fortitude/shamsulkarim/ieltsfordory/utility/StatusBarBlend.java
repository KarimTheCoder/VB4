package com.fortitude.shamsulkarim.ieltsfordory.utility;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.ColorInt;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Paints the status bar to match a header and lets that header draw behind it.
 * On current Android releases the status bar is transparent, so the matching
 * color has to come from the view underneath it.
 */
public final class StatusBarBlend {

    private StatusBarBlend() {
    }

    public static void paint(Window window, @ColorInt int color) {
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(color);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(Color.luminance(color) > 0.5f);
        }
    }

    /**
     * Grows a fixed-height header by the status-bar inset and pads its contents
     * down, so the header background fills the status bar.
     */
    public static void extendUnderStatusBar(View header) {
        final int baseHeight = header.getLayoutParams().height;
        ViewCompat.setOnApplyWindowInsetsListener(header, (view, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (baseHeight > 0 && params.height != baseHeight + top) {
                params.height = baseHeight + top;
                view.setLayoutParams(params);
            }
            if (view.getPaddingTop() != top) {
                view.setPadding(view.getPaddingLeft(), top, view.getPaddingRight(), view.getPaddingBottom());
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(header);
    }
}
