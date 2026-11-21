package com.example.app_loan_barre_tom_perdrijat.ui.table;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentStartAlertBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.CardText;

// écran 2.4 : tout le monde boit, le Master continue quand c'est bu
public class StartAlertFragment extends Fragment {

    private FragmentStartAlertBinding binding;
    private GameMasterViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentStartAlertBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(GameMasterViewModel.class);

        String card = CardText.format(requireContext(), viewModel.getEngine().getStartCard());
        binding.tvReason.setText(getString(R.string.alert_reason, card));
        binding.btnContinue.setOnClickListener(v -> startTable());

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // pas de retour : il faut d'abord boire
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void startTable() {
        viewModel.startFirstTurn();
        NavHostFragment.findNavController(this).navigate(R.id.action_alert_to_table);
    }
}
