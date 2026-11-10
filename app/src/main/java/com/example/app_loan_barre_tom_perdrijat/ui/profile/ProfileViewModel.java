package com.example.app_loan_barre_tom_perdrijat.ui.profile;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.app_loan_barre_tom_perdrijat.data.model.Profile;

public class ProfileViewModel extends AndroidViewModel {

    public static final int MIN_WEIGHT = 30;
    public static final int MAX_WEIGHT = 250;

    private static final String PREFS = "profile";
    private static final String KEY_PSEUDO = "pseudo";
    private static final String KEY_MALE = "male";
    private static final String KEY_WEIGHT = "weight";
    private static final String KEY_YOUNG = "young";

    private SharedPreferences prefs;
    private MutableLiveData<Profile> profile = new MutableLiveData<>();

    public ProfileViewModel(Application app) {
        super(app);
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        loadProfile();
    }

    public LiveData<Profile> getProfile() {
        return profile;
    }

    // le profil est complet quand il y a un pseudo et un poids
    public boolean hasProfile() {
        Profile current = profile.getValue();
        return !current.getPseudo().isEmpty() && current.getWeight() > 0;
    }

    public boolean isWeightValid(int weight) {
        return weight >= MIN_WEIGHT && weight <= MAX_WEIGHT;
    }

    public void saveProfile(Profile newProfile) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_PSEUDO, newProfile.getPseudo());
        editor.putBoolean(KEY_MALE, newProfile.isMale());
        editor.putInt(KEY_WEIGHT, newProfile.getWeight());
        editor.putBoolean(KEY_YOUNG, newProfile.isYoung());
        editor.apply();
        profile.setValue(newProfile);
    }

    public void savePseudo(String pseudo) {
        Profile old = profile.getValue();
        Profile newProfile = new Profile(pseudo, old.isMale(), old.getWeight(), old.isYoung());
        saveProfile(newProfile);
    }

    public void eraseProfile() {
        prefs.edit().clear().apply();
        loadProfile();
    }

    private void loadProfile() {
        String pseudo = prefs.getString(KEY_PSEUDO, "");
        boolean male = prefs.getBoolean(KEY_MALE, true);
        int weight = prefs.getInt(KEY_WEIGHT, 0);
        boolean young = prefs.getBoolean(KEY_YOUNG, false);
        profile.setValue(new Profile(pseudo, male, weight, young));
    }
}
