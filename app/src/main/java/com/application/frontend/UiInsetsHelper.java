package com.application.frontend;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class UiInsetsHelper {

    private UiInsetsHelper() {
    }

    public static void setupEdgeToEdge(AppCompatActivity activity, View rootView, View toolbarView) {
        EdgeToEdge.enable(activity);
        if (rootView == null) {
            return;
        }
        final int origLeft = rootView.getPaddingLeft();
        final int origTop = rootView.getPaddingTop();
        final int origRight = rootView.getPaddingRight();
        final int origBottom = rootView.getPaddingBottom();

        final int tbLeft = toolbarView != null ? toolbarView.getPaddingLeft() : 0;
        final int tbTop = toolbarView != null ? toolbarView.getPaddingTop() : 0;
        final int tbRight = toolbarView != null ? toolbarView.getPaddingRight() : 0;
        final int tbBottom = toolbarView != null ? toolbarView.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets sysBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPad = Math.max(sysBars.bottom, ime.bottom);

            if (toolbarView != null) {
                toolbarView.setPadding(
                        tbLeft + sysBars.left,
                        tbTop + sysBars.top,
                        tbRight + sysBars.right,
                        tbBottom
                );
                v.setPadding(
                        origLeft + sysBars.left,
                        origTop,
                        origRight + sysBars.right,
                        origBottom + bottomPad
                );
            } else {
                v.setPadding(
                        origLeft + sysBars.left,
                        origTop + sysBars.top,
                        origRight + sysBars.right,
                        origBottom + bottomPad
                );
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(rootView);
    }
}
