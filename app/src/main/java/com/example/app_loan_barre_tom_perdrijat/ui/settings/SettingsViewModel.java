package com.example.app_loan_barre_tom_perdrijat.ui.settings;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.lifecycle.AndroidViewModel;

public class SettingsViewModel extends AndroidViewModel {

    private static final String PREFS = "settings";
    private static final String KEY_DARK = "dark";

    private SharedPreferences prefs;

    public SettingsViewModel(Application app) {
        super(app);
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // appelée au démarrage de l'app, sombre par défaut
    public static void applySavedTheme(Context context) {
        SharedPreferences saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean dark = saved.getBoolean(KEY_DARK, true);
        applyTheme(dark);
    }

    public boolean isDark() {
        return prefs.getBoolean(KEY_DARK, true);
    }

    public void setDark(boolean dark) {
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
        applyTheme(dark);
    }

    // "fr" ou "en", l'écran est redessiné tout seul
    public void setLanguage(String language) {
        LocaleListCompat locales = LocaleListCompat.forLanguageTags(language);
        AppCompatDelegate.setApplicationLocales(locales);
    }

    private static void applyTheme(boolean dark) {
        if (dark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
