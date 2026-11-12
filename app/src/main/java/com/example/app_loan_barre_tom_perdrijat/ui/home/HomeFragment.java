package com.example.app_loan_barre_tom_perdrijat.ui.home;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentHomeBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.profile.ProfileViewModel;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ProfileViewModel profileViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        binding.btnCreate.setOnClickListener(v -> createTable());
        binding.btnJoin.setOnClickListener(v -> joinTable());
        binding.btnSettings.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_settings);
        });
    }

    // on revient du choix du jeu : l'orientation est de nouveau libre
    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // sans profil on passe d'abord par le profil
    private void createTable() {
        if (profileViewModel.hasProfile()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_game_choice);
        } else {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_profile);
        }
    }

    private void joinTable() {
        if (profileViewModel.hasProfile()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_scanner);
        } else {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_profile);
        }
    }
}
