package com.example.app_loan_barre_tom_perdrijat.ui.table;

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
import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentGameOverBinding;
import com.example.app_loan_barre_tom_perdrijat.engine.GameEngine;
import com.example.app_loan_barre_tom_perdrijat.engine.GameState;
import com.example.app_loan_barre_tom_perdrijat.engine.Player;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyMasterViewModel;

// écran de fin : la partie est terminée, on rejoue ou on quitte
public class GameOverFragment extends Fragment {

    private FragmentGameOverBinding binding;
    private GameMasterViewModel gameViewModel;
    private LobbyMasterViewModel lobbyViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGameOverBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        gameViewModel = new ViewModelProvider(requireActivity()).get(GameMasterViewModel.class);
        lobbyViewModel = new ViewModelProvider(requireActivity()).get(LobbyMasterViewModel.class);

        GameEngine engine = gameViewModel.getEngine();
        Player loser = engine.getPlayers().get(engine.getCurrentPlayer());
        binding.tvLoser.setText(getString(R.string.table_round_over, loser.getName(), engine.getScore()));

        binding.btnReplay.setOnClickListener(v -> replay());
        binding.btnQuit.setOnClickListener(v -> quit());
        gameViewModel.getTable().observe(getViewLifecycleOwner(), table -> checkTable(table));
        lobbyViewModel.getRequests().observe(getViewLifecycleOwner(), packet -> handleRequest(packet));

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

    private void handleRequest(GamePacket packet) {
        if (packet == null) {
            return;
        }
        gameViewModel.onRequest(packet);
        lobbyViewModel.clearRequest();
    }

    private void replay() {
        if (!gameViewModel.replay()) {
            Toast.makeText(requireContext(), R.string.over_empty, Toast.LENGTH_SHORT).show();
        }
    }

    // une nouvelle manche démarre (bouton du Master ou d'un joueur) : retour au lancement
    private void checkTable(GameEngine table) {
        if (table.getState() == GameState.INITIAL_DRAW) {
            NavHostFragment.findNavController(this).navigate(R.id.action_over_to_launch);
        }
    }

    private void quit() {
        lobbyViewModel.stopServer();
        NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
    }
}
