package com.example.app_loan_barre_tom_perdrijat.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentSettingsBinding;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.btnAccount.setOnClickListener(v -> goTo(R.id.action_settings_to_account));
        binding.btnProfile.setOnClickListener(v -> goTo(R.id.action_settings_to_profile));
        binding.btnLanguage.setOnClickListener(v -> goTo(R.id.action_settings_to_language));

        binding.swDark.setChecked(viewModel.isDark());
        binding.swDark.setOnCheckedChangeListener((button, checked) -> viewModel.setDark(checked));
        binding.btnTheme.setOnClickListener(v -> binding.swDark.toggle());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void goTo(int action) {
        NavHostFragment.findNavController(this).navigate(action);
    }
}
