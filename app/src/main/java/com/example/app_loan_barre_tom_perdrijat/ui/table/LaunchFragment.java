package com.example.app_loan_barre_tom_perdrijat.ui.table;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentLaunchBinding;

// écran 2.1 : compte à rebours avant le tirage d'amorce
public class LaunchFragment extends Fragment {

    private static final int COUNTDOWN_MS = 3000;
    private static final int TICK_MS = 1000;
    private static final int ROUND_MS = 500;

    private FragmentLaunchBinding binding;
    private CountDownTimer timer;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLaunchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GameMasterViewModel viewModel = new ViewModelProvider(requireActivity()).get(GameMasterViewModel.class);

        int count = viewModel.getEngine().getPlayers().size();
        binding.tvInfo.setText(getString(R.string.launch_info, count));
        binding.tvCountdown.setText(String.valueOf(COUNTDOWN_MS / TICK_MS));

        timer = new CountDownTimer(COUNTDOWN_MS, TICK_MS) {
            @Override
            public void onTick(long millisLeft) {
                long seconds = (millisLeft + ROUND_MS) / TICK_MS;
                binding.tvCountdown.setText(String.valueOf(seconds));
            }

            @Override
            public void onFinish() {
                NavHostFragment.findNavController(LaunchFragment.this).navigate(R.id.action_launch_to_start_card);
            }
        };
        timer.start();

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // pas de retour pendant le lancement de la manche
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        timer.cancel();
        binding = null;
    }
}
