package com.example.app_loan_barre_tom_perdrijat.ui.table;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentTableBinding;
import com.example.app_loan_barre_tom_perdrijat.engine.Card;
import com.example.app_loan_barre_tom_perdrijat.engine.GameEngine;
import com.example.app_loan_barre_tom_perdrijat.engine.GameState;
import com.example.app_loan_barre_tom_perdrijat.engine.Player;
import com.example.app_loan_barre_tom_perdrijat.ui.CardText;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyMasterViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// écran 3.1 : la table centrale, posée entre les joueurs
public class TableFragment extends Fragment {

    private static final int MAX_ONE_ROW = 4;
    private static final int ROWS = 2;

    private FragmentTableBinding binding;
    private GameMasterViewModel gameViewModel;
    private LobbyMasterViewModel lobbyViewModel;
    private TablePlayerAdapter adapter = new TablePlayerAdapter();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentTableBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        gameViewModel = new ViewModelProvider(requireActivity()).get(GameMasterViewModel.class);
        lobbyViewModel = new ViewModelProvider(requireActivity()).get(LobbyMasterViewModel.class);

        binding.rvPlayers.setLayoutManager(makeLayoutManager());
        binding.rvPlayers.setAdapter(adapter);

        gameViewModel.getTable().observe(getViewLifecycleOwner(), engine -> showTable(engine));
        lobbyViewModel.getRequests().observe(getViewLifecycleOwner(), packet -> handleRequest(packet));

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                askQuit();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // au-delà de 4 joueurs, la rangée passe sur 2 lignes
    private RecyclerView.LayoutManager makeLayoutManager() {
        int count = gameViewModel.getEngine().getPlayers().size();
        if (count > MAX_ONE_ROW) {
            return new GridLayoutManager(requireContext(), ROWS, RecyclerView.HORIZONTAL, false);
        }
        return new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
    }

    private void handleRequest(GamePacket packet) {
        if (packet == null) {
            return;
        }
        gameViewModel.onRequest(packet);
        lobbyViewModel.clearRequest();
    }

    private void showTable(GameEngine engine) {
        if (engine.getState() == GameState.ROUND_SUMMARY) {
            NavHostFragment.findNavController(this).navigate(R.id.action_table_to_over);
            return;
        }
        binding.tvScore.setText(String.valueOf(engine.getScore()));
        binding.tvDeck.setText(getString(R.string.table_deck, engine.getDeckSize()));
        showDirection(engine.getDirection());
        showLastCard(engine.getLastCard());
        adapter.setPlayers(engine.getPlayers(), engine.getCurrentPlayer());
        showInfo(engine);
    }

    private void showDirection(int direction) {
        if (direction == 1) {
            binding.tvDirection.setText(R.string.table_direction_cw);
        } else {
            binding.tvDirection.setText(R.string.table_direction_ccw);
        }
    }

    private void showLastCard(Card card) {
        if (card == null) {
            return;
        }
        binding.tvLastCard.setText(CardText.format(requireContext(), card));
        binding.tvLastCard.setTextColor(CardText.getColor(requireContext(), card));
        String lastPlayer = gameViewModel.getLastPlayer();
        if (lastPlayer.isEmpty()) {
            binding.tvLastBy.setText(R.string.table_last_start);
        } else {
            binding.tvLastBy.setText(getString(R.string.table_last_by, lastPlayer));
        }
    }

    // message sous le score : fin de manche ou gorgées à distribuer
    private void showInfo(GameEngine engine) {
        GameState state = engine.getState();
        Player active = engine.getPlayers().get(engine.getCurrentPlayer());
        if (state == GameState.AWAITING_DISTRIBUTION) {
            binding.tvInfo.setText(getString(R.string.table_distribution, active.getName(), engine.getPendingSips()));
        } else {
            binding.tvInfo.setText("");
        }
    }

    private void askQuit() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.quit_title);
        builder.setMessage(R.string.quit_message);
        builder.setPositiveButton(R.string.lobby_quit, (dialog, which) -> quit());
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void quit() {
        lobbyViewModel.stopServer();
        NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
    }
}
