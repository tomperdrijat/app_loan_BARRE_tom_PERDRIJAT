package com.example.app_loan_barre_tom_perdrijat.ui.hand;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.network.EventType;
import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;
import com.example.app_loan_barre_tom_perdrijat.data.network.PlayerClient;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentDealBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyClientViewModel;

// écran 2.2 : distribution des cartes, la main s'affiche après 3 s
public class DealFragment extends Fragment {

    private static final int DEAL_MS = 3000;

    private FragmentDealBinding binding;
    private LobbyClientViewModel viewModel;
    private CountDownTimer timer;
    private boolean timeDone = false;
    private boolean stateReady = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDealBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyClientViewModel.class);

        timer = new CountDownTimer(DEAL_MS, DEAL_MS) {
            @Override
            public void onTick(long millisLeft) {
            }

            @Override
            public void onFinish() {
                timeDone = true;
                goToHand();
            }
        };
        timer.start();

        viewModel.getGame().observe(getViewLifecycleOwner(), packet -> checkGame(packet));
        viewModel.getStatus().observe(getViewLifecycleOwner(), status -> checkStatus(status));

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // pas de retour pendant la distribution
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

    // la main arrive avec le premier STATE du Master
    private void checkGame(GamePacket packet) {
        if (packet != null && packet.getType() == EventType.STATE) {
            stateReady = true;
            goToHand();
        }
    }

    private void goToHand() {
        if (timeDone && stateReady) {
            NavHostFragment.findNavController(this).navigate(R.id.action_deal_to_hand);
        }
    }

    // le Master a fermé la table
    private void checkStatus(int status) {
        if (status == PlayerClient.CLOSED || status == PlayerClient.FAILED) {
            Toast.makeText(requireContext(), R.string.table_closed, Toast.LENGTH_LONG).show();
            viewModel.leave();
            NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
        }
    }
}
