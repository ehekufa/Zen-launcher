package git.artdeell.mojo.utils;

import android.app.Activity;
import android.content.Context;
import android.util.TypedValue;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.preference.PreferenceManager;

import git.artdeell.mojo.R;

/**
 * Launcher colour themes: light, dark and femboy.
 * Every palette colour is exposed as a theme attribute (tc_*), so views read the active theme
 * through {@link #color(Context, int)} instead of a fixed colour resource.
 */
public final class ThemeManager {
    public static final String PREF_APP_THEME = "app_theme";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_FEMBOY = "femboy";
    public static final String THEME_NEW_YEAR = "newyear";

    private ThemeManager() {}

    public static String getThemeName(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_APP_THEME, THEME_LIGHT);
    }

    private static int styleFor(String themeName) {
        switch (themeName) {
            case THEME_DARK: return R.style.MojoLauncher_Dark;
            case THEME_FEMBOY: return R.style.MojoLauncher_Femboy;
            case THEME_NEW_YEAR: return R.style.MojoLauncher_NewYear;
            default: return R.style.MojoLauncher;
        }
    }

    /** Must be called before super.onCreate() of an activity. */
    public static void apply(Activity activity) {
        activity.setTheme(styleFor(getThemeName(activity)));
    }

    @ColorInt
    public static int color(Context context, @AttrRes int attr) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return value.data;
        }
        return 0xFFFFFFFF;
    }
}
