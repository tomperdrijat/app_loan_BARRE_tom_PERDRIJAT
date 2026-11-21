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
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentStartCardBinding;
import com.example.app_loan_barre_tom_perdrijat.engine.Card;
import com.example.app_loan_barre_tom_perdrijat.engine.GameEngine;
import com.example.app_loan_barre_tom_perdrijat.ui.CardText;

// écran 2.3 : tirage de la carte d'amorce
public class StartCardFragment extends Fragment {

    private static final int SHOW_MS = 2000;

    private FragmentStartCardBinding binding;
    private GameMasterViewModel viewModel;
    private CountDownTimer timer;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentStartCardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(GameMasterViewModel.class);

        Card card = viewModel.drawStartCard();
        showCard(card);

        timer = new CountDownTimer(SHOW_MS, SHOW_MS) {
            @Override
            public void onTick(long millisLeft) {
            }

            @Override
            public void onFinish() {
                goNext();
            }
        };
        timer.start();

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // pas de retour pendant le tirage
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

    private void showCard(Card card) {
        GameEngine engine = viewModel.getEngine();
        binding.tvStartCard.setText(CardText.format(requireContext(), card));
        binding.tvStartCard.setTextColor(CardText.getColor(requireContext(), card));
        binding.tvStartScore.setText(getString(R.string.start_score, engine.getScore()));
        binding.tvRuleHint.setText(makeHint(card, engine.getScore()));
    }

    private String makeHint(Card card, int score) {
        if (card.getRank() == Card.KING) {
            return getString(R.string.start_hint_king);
        }
        if (card.getRank() == GameEngine.TEN) {
            return getString(R.string.start_hint_ten);
        }
        return getString(R.string.start_hint, score);
    }

    // Roi ou 10 : alerte "Tout le monde boit", sinon on lance directement la table
    private void goNext() {
        if (viewModel.getEngine().isEveryoneDrinks()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_start_card_to_alert);
        } else {
            viewModel.startFirstTurn();
            NavHostFragment.findNavController(this).navigate(R.id.action_start_card_to_table);
        }
    }
}
