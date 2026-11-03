package com.example.app_loan_barre_tom_perdrijat.ui.home;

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

        binding.btnCreate.setOnClickListener(v -> openProfileIfMissing());
        binding.btnJoin.setOnClickListener(v -> openProfileIfMissing());
        binding.btnSettings.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_settings);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // premier lancement : le profil d'abord. Le choix du jeu et le scanner viendront après.
    private void openProfileIfMissing() {
        if (!profileViewModel.hasProfile()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_profile);
        }
    }
}
