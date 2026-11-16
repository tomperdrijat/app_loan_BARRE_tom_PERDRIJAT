package com.example.app_loan_barre_tom_perdrijat.ui.gamechoice;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentGameChoiceBinding;

public class GameChoiceFragment extends Fragment {

    private FragmentGameChoiceBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGameChoiceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GameChoiceViewModel viewModel = new ViewModelProvider(this).get(GameChoiceViewModel.class);

        View.OnClickListener chooseListener = v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_game_choice_to_lobby_master);
        };
        viewModel.getGames().observe(getViewLifecycleOwner(), games -> {
            binding.rvGames.setAdapter(new GameAdapter(games, chooseListener));
        });
        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
    }

    // le Master reste en paysage tant qu'on est sur cet écran
    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
