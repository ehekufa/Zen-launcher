package git.artdeell.mojo.input.buttons;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.TypedValue;

import androidx.core.graphics.ColorUtils;

public class BackgroundTint {
    public static final int BACKGROUND_DEFAULT_TINT_ALPHA = 235;
    public static final int BACKGROUND_TOGGLE_TINT_ALPHA = 200;

    private static int lastTheme = System.identityHashCode(BackgroundTint.class);

    private static final int[] sDefaultTint = new int[] {
            ColorUtils.setAlphaComponent(Color.WHITE, BACKGROUND_DEFAULT_TINT_ALPHA)
    };
    // [0] = toggled (accent, replaced in applyToggleTint), [1] = normal (white)
    private static final int[] sToggleColors = new int[] {
            ColorUtils.setAlphaComponent(Color.WHITE, BACKGROUND_TOGGLE_TINT_ALPHA),
            ColorUtils.setAlphaComponent(Color.WHITE, BACKGROUND_DEFAULT_TINT_ALPHA)
    };

    // An empty state is the fallback: without it, unactivated buttons turned black
    public static final ColorStateList DEFAULT_TINT_LIST = new ColorStateList(
            new int[][] { new int[0] }, sDefaultTint
    );
    public static final ColorStateList TOGGLE_TINT_LIST = new ColorStateList(
            new int[][] { new int[] {android.R.attr.state_activated}, new int[0] }, sToggleColors
    );

    public static void applyToggleTint(Context context) {
        Resources.Theme theme = context.getTheme();
        int themeHash = theme.hashCode();
        if(themeHash == lastTheme) return;
        final TypedValue value = new TypedValue();
        theme.resolveAttribute(android.R.attr.colorAccent, value, true);
        sToggleColors[0] = ColorUtils.setAlphaComponent(value.data, BACKGROUND_TOGGLE_TINT_ALPHA);
        lastTheme = themeHash;
    }
}
