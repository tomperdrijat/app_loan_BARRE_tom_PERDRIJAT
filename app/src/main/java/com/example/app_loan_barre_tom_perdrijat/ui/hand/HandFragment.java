package com.example.app_loan_barre_tom_perdrijat.ui.hand;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.network.EventType;
import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;
import com.example.app_loan_barre_tom_perdrijat.data.network.PlayerClient;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentHandBinding;
import com.example.app_loan_barre_tom_perdrijat.engine.Card;
import com.example.app_loan_barre_tom_perdrijat.engine.GameEngine;
import com.example.app_loan_barre_tom_perdrijat.ui.CardText;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyClientViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

// écrans 3.2 et 3.3 : ma main, active quand c'est mon tour
public class HandFragment extends Fragment {

    private static final float DISABLED_ALPHA = 0.4f;
    private static final int RAISE_DP = 16;
    private static final int DRINK_MS = 4000;

    private FragmentHandBinding binding;
    private LobbyClientViewModel viewModel;
    private MaterialCardView[] cardViews;
    private TextView[] cardTexts;
    private List<Card> hand;
    private boolean myTurn = false;
    private int score;
    private int selected = -1;
    private AlertDialog drinkDialog;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHandBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyClientViewModel.class);

        cardViews = new MaterialCardView[] {
                binding.cvHand1, binding.cvHand2, binding.cvHand3, binding.cvHand4 };
        cardTexts = new TextView[] {
                binding.tvCard1, binding.tvCard2, binding.tvCard3, binding.tvCard4 };
        for (int i = 0; i < cardViews.length; i++) {
            int index = i;
            cardViews[i].setOnClickListener(v -> selectCard(index));
        }

        viewModel.getGame().observe(getViewLifecycleOwner(), packet -> showState(packet));
        viewModel.getStatus().observe(getViewLifecycleOwner(), status -> checkStatus(status));
        binding.btnPlay.setOnClickListener(v -> playSelected());
        binding.btnOk.setOnClickListener(v -> binding.llAlert.setVisibility(View.GONE));

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                askLeave();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        closeDrinkDialog();
        binding = null;
    }

    // chaque message du Master remplace tout l'affichage
    private void showState(GamePacket packet) {
        if (packet == null || packet.getType() != EventType.STATE) {
            return;
        }
        hand = packet.getHand();
        myTurn = packet.isMyTurn();
        score = packet.getScore();
        selected = -1;
        showHeader(packet);
        showCards();
        binding.tvSips.setText(getString(R.string.hand_sips, packet.getSips()));
        if (packet.isEveryoneDrinks()) {
            binding.llAlert.setVisibility(View.VISIBLE);
        }
        if (packet.getDrinkSips() > 0) {
            showDrink(packet);
        }
        if (packet.isDistributing()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_hand_to_distribute);
        }
        if (packet.isRoundOver()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_hand_to_player_over);
        }
    }

    // écran 3.4 : le joueur doit boire, la fenêtre se ferme seule après 4 s
    private void showDrink(GamePacket packet) {
        String message;
        if (packet.getDrinkFrom() == null || packet.getDrinkFrom().isEmpty()) {
            message = getString(R.string.drink_cross, packet.getDrinkSips(), packet.getScore());
        } else {
            message = getString(R.string.drink_received, packet.getDrinkFrom(), packet.getDrinkSips());
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.drink_title);
        builder.setMessage(message);
        builder.setPositiveButton(R.string.alert_ok, null);
        closeDrinkDialog();
        drinkDialog = builder.show();
        binding.getRoot().postDelayed(new Runnable() {
            @Override
            public void run() {
                closeDrinkDialog();
            }
        }, DRINK_MS);
    }

    private void closeDrinkDialog() {
        if (drinkDialog != null && drinkDialog.isShowing()) {
            drinkDialog.dismiss();
        }
    }

    private void showHeader(GamePacket packet) {
        binding.tvScore.setText(String.valueOf(packet.getScore()));
        if (packet.getDirection() == 1) {
            binding.tvDirection.setText(R.string.table_direction_cw);
        } else {
            binding.tvDirection.setText(R.string.table_direction_ccw);
        }
        int color = ContextCompat.getColor(requireContext(), R.color.text_secondary);
        if (packet.isRoundOver()) {
            binding.tvTurn.setText(getString(R.string.hand_round_over, packet.getActivePlayer(), packet.getScore()));
            color = ContextCompat.getColor(requireContext(), R.color.red);
        } else if (myTurn) {
            binding.tvTurn.setText(R.string.hand_your_turn);
            color = ContextCompat.getColor(requireContext(), R.color.green);
        } else if (packet.getPendingSips() > 0) {
            binding.tvTurn.setText(getString(R.string.hand_distributing, packet.getActivePlayer(), packet.getPendingSips()));
        } else {
            binding.tvTurn.setText(getString(R.string.hand_turn_of, packet.getActivePlayer()));
        }
        binding.tvTurn.setTextColor(color);
    }

    // une carte en main est affichée, les places vides restent invisibles
    private void showCards() {
        for (int i = 0; i < cardViews.length; i++) {
            if (i < hand.size()) {
                Card card = hand.get(i);
                cardViews[i].setVisibility(View.VISIBLE);
                cardTexts[i].setText(CardText.format(requireContext(), card));
                cardTexts[i].setTextColor(CardText.getColor(requireContext(), card));
            } else {
                cardViews[i].setVisibility(View.INVISIBLE);
            }
        }
        refreshSelection();
    }

    // carte choisie : surélevée avec un contour vert, cartes grisées hors de mon tour
    private void refreshSelection() {
        float raise = RAISE_DP * getResources().getDisplayMetrics().density;
        int green = ContextCompat.getColor(requireContext(), R.color.green);
        int ivory = ContextCompat.getColor(requireContext(), R.color.ivory);
        for (int i = 0; i < cardViews.length; i++) {
            if (i == selected) {
                cardViews[i].setTranslationY(-raise);
                cardViews[i].setStrokeColor(green);
            } else {
                cardViews[i].setTranslationY(0);
                cardViews[i].setStrokeColor(ivory);
            }
            if (myTurn) {
                cardViews[i].setAlpha(1f);
            } else {
                cardViews[i].setAlpha(DISABLED_ALPHA);
            }
        }
        binding.btnPlay.setEnabled(myTurn && selected >= 0);
    }

    private void selectCard(int index) {
        if (!myTurn || index >= hand.size()) {
            return;
        }
        selected = index;
        refreshSelection();
    }

    // le Valet et le Joker demandent un choix avant d'être posés
    private void playSelected() {
        Card card = hand.get(selected);
        if (card.getRank() == Card.JACK) {
            askJack();
        } else if (card.isJoker()) {
            askJoker();
        } else {
            sendCard(0);
        }
    }

    // choice : +10 ou -10 pour le Valet, le score pour le Joker, 0 sinon
    private void sendCard(int choice) {
        viewModel.playCard(selected, choice);
        myTurn = false;
        selected = -1;
        refreshSelection();
    }

    // écran 4.1
    private void askJack() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.jack_title);
        builder.setMessage(getString(R.string.jack_message, score));
        builder.setPositiveButton(R.string.jack_plus, (dialog, which) -> sendCard(GameEngine.JACK_VALUE));
        builder.setNegativeButton(R.string.jack_minus, (dialog, which) -> sendCard(-GameEngine.JACK_VALUE));
        builder.setNeutralButton(R.string.cancel, null);
        AlertDialog dialog = builder.show();
        // -10 est interdit sous 10
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(score >= GameEngine.TEN);
    }

    // écran 4.2
    private void askJoker() {
        View content = getLayoutInflater().inflate(R.layout.dialog_joker, null);
        EditText input = content.findViewById(R.id.et_custom_score);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.joker_title);
        builder.setView(content);
        builder.setPositiveButton(R.string.joker_validate, null);
        builder.setNegativeButton(R.string.joker_kamikaze, (dialog, which) -> askKamikaze());
        builder.setNeutralButton(R.string.cancel, null);
        AlertDialog dialog = builder.show();
        // Valider reste ouvert tant que le score n'est pas valide
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> checkJoker(dialog, input));
    }

    private void checkJoker(AlertDialog dialog, EditText input) {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            input.setError(getString(R.string.joker_error, GameEngine.MAX_SCORE));
            return;
        }
        int chosen = Integer.parseInt(text);
        if (chosen > GameEngine.MAX_SCORE) {
            input.setError(getString(R.string.joker_error, GameEngine.MAX_SCORE));
            return;
        }
        dialog.dismiss();
        sendCard(chosen);
    }

    // écran 4.3
    private void askKamikaze() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.kamikaze_title);
        builder.setMessage(getString(R.string.kamikaze_message, GameEngine.MAX_SCORE));
        builder.setPositiveButton(R.string.kamikaze_confirm, (dialog, which) -> sendCard(GameEngine.MAX_SCORE));
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    // le Master a fermé la table
    private void checkStatus(int status) {
        if (status == PlayerClient.CLOSED || status == PlayerClient.FAILED) {
            Toast.makeText(requireContext(), R.string.table_closed, Toast.LENGTH_LONG).show();
            leaveTable();
        }
    }

    private void askLeave() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(R.string.hand_leave_title);
        builder.setMessage(R.string.hand_leave_message);
        builder.setPositiveButton(R.string.client_leave, (dialog, which) -> leaveTable());
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void leaveTable() {
        viewModel.leave();
        NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
    }
}
