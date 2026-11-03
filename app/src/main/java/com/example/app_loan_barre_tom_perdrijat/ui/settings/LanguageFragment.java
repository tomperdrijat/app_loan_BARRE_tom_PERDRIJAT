package com.example.app_loan_barre_tom_perdrijat.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentLanguageBinding;

public class LanguageFragment extends Fragment {

    private FragmentLanguageBinding binding;
    private SettingsViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLanguageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        checkCurrentLanguage();
        binding.rgLanguage.setOnCheckedChangeListener((group, checkedId) -> changeLanguage(checkedId));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void checkCurrentLanguage() {
        String language = getResources().getConfiguration().getLocales().get(0).getLanguage();
        if (language.equals("en")) {
            binding.rbEn.setChecked(true);
        } else {
            binding.rbFr.setChecked(true);
        }
    }

    private void changeLanguage(int checkedId) {
        if (checkedId == R.id.rb_en) {
            viewModel.setLanguage("en");
        } else {
            viewModel.setLanguage("fr");
        }
    }
}
