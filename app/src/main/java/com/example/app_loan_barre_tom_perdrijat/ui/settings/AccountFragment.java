package com.example.app_loan_barre_tom_perdrijat.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentAccountBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.profile.ProfileViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AccountFragment extends Fragment {

    private FragmentAccountBinding binding;
    private ProfileViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        viewModel.getProfile().observe(getViewLifecycleOwner(), profile -> showPseudo(profile.getPseudo()));

        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.btnEditProfile.setOnClickListener(v -> editProfile());
        binding.btnErase.setOnClickListener(v -> askErase());
        binding.etPseudo.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                savePseudo();
            }
        });
    }

    // le champ garde le focus si on quitte l'écran directement
    @Override
    public void onPause() {
        super.onPause();
        if (binding != null) {
            savePseudo();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void showPseudo(String pseudo) {
        String current = binding.etPseudo.getText().toString();
        if (!current.equals(pseudo)) {
            binding.etPseudo.setText(pseudo);
        }
    }

    private void savePseudo() {
        String pseudo = binding.etPseudo.getText().toString().trim();
        if (pseudo.isEmpty()) {
            showPseudo(viewModel.getProfile().getValue().getPseudo());
            return;
        }
        viewModel.savePseudo(pseudo);
    }

    private void editProfile() {
        savePseudo();
        NavHostFragment.findNavController(this).navigate(R.id.action_account_to_profile);
    }

    private void askErase() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.erase_title);
        builder.setMessage(R.string.erase_message);
        builder.setPositiveButton(R.string.erase_confirm, (dialog, which) -> viewModel.eraseProfile());
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }
}
