package com.example.app_loan_barre_tom_perdrijat.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.model.Profile;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        if (savedInstanceState == null) {
            fillForm();
        }
        binding.btnSave.setOnClickListener(v -> saveProfile());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void fillForm() {
        Profile profile = viewModel.getProfile().getValue();
        binding.etPseudo.setText(profile.getPseudo());
        if (profile.getWeight() > 0) {
            binding.etWeight.setText(String.valueOf(profile.getWeight()));
        }
        if (profile.isMale()) {
            binding.rbMale.setChecked(true);
        } else {
            binding.rbFemale.setChecked(true);
        }
        binding.cbYoung.setChecked(profile.isYoung());
    }

    private void saveProfile() {
        String pseudo = binding.etPseudo.getText().toString().trim();
        if (pseudo.isEmpty()) {
            binding.etPseudo.setError(getString(R.string.profile_error_pseudo));
            return;
        }
        int weight = readWeight();
        if (!viewModel.isWeightValid(weight)) {
            String message = getString(R.string.profile_error_weight,
                    ProfileViewModel.MIN_WEIGHT, ProfileViewModel.MAX_WEIGHT);
            binding.etWeight.setError(message);
            return;
        }
        boolean male = binding.rbMale.isChecked();
        boolean young = binding.cbYoung.isChecked();
        viewModel.saveProfile(new Profile(pseudo, male, weight, young));
        NavHostFragment.findNavController(this).popBackStack();
    }

    private int readWeight() {
        String text = binding.etWeight.getText().toString().trim();
        if (text.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(text);
    }
}
