package com.example.app_loan_barre_tom_perdrijat.ui.hand;

import android.os.Bundle;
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
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentPlayerOverBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyClientViewModel;

// écran de fin du joueur : on rejoue avec la table ou on la quitte
public class PlayerOverFragment extends Fragment {

    private FragmentPlayerOverBinding binding;
    private LobbyClientViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPlayerOverBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyClientViewModel.class);

        GamePacket packet = viewModel.getGame().getValue();
        if (packet != null && packet.getType() == EventType.STATE) {
            binding.tvLoser.setText(getString(R.string.table_round_over, packet.getActivePlayer(), packet.getScore()));
        }

        binding.btnReplay.setOnClickListener(v -> replay());
        binding.btnQuit.setOnClickListener(v -> leaveTable());
        viewModel.getGame().observe(getViewLifecycleOwner(), game -> checkGame(game));
        viewModel.getStatus().observe(getViewLifecycleOwner(), status -> checkStatus(status));

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // pas de retour : on rejoue ou on quitte avec les boutons
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // le Master relance la manche pour tous les joueurs connectés
    private void replay() {
        viewModel.replay();
        binding.btnReplay.setEnabled(false);
    }

    // la nouvelle manche démarre : retour à la distribution des cartes
    private void checkGame(GamePacket game) {
        if (game != null && game.getType() == EventType.GAME_START) {
            NavHostFragment.findNavController(this).navigate(R.id.action_player_over_to_deal);
        }
    }

    // le Master a fermé la table
    private void checkStatus(int status) {
        if (status == PlayerClient.CLOSED || status == PlayerClient.FAILED) {
            Toast.makeText(requireContext(), R.string.table_closed, Toast.LENGTH_LONG).show();
            leaveTable();
        }
    }

    private void leaveTable() {
        viewModel.leave();
        NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
    }
}
