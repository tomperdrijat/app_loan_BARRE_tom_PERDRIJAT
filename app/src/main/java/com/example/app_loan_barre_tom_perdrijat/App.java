package com.example.app_loan_barre_tom_perdrijat;

import android.app.Application;

import com.example.app_loan_barre_tom_perdrijat.ui.settings.SettingsViewModel;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        SettingsViewModel.applySavedTheme(this);
    }
}
