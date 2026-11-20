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
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentDistributeBinding;
import com.example.app_loan_barre_tom_perdrijat.databinding.ItemDistributeBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyClientViewModel;

import java.util.ArrayList;
import java.util.List;

// écran 5.1 : le joueur actif répartit ses gorgées entre les autres joueurs
public class DistributeFragment extends Fragment {

    private FragmentDistributeBinding binding;
    private LobbyClientViewModel viewModel;
    private ItemDistributeBinding[] rows;
    private int[] amounts;
    private int seat;
    private int total;
    private boolean sent = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDistributeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyClientViewModel.class);
        GamePacket packet = viewModel.getGame().getValue();
        if (packet == null || packet.getPlayers() == null) {
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }
        seat = packet.getSeat();
        total = packet.getPendingSips();
        amounts = new int[packet.getPlayers().size()];
        rows = new ItemDistributeBinding[amounts.length];
        buildRows(packet.getPlayers());
        refresh();

        viewModel.getGame().observe(getViewLifecycleOwner(), game -> checkGame(game));
        viewModel.getStatus().observe(getViewLifecycleOwner(), status -> checkStatus(status));
        binding.btnValidate.setOnClickListener(v -> sendAmounts());

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // pas de retour : il faut distribuer toutes les gorgées
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // une ligne par autre joueur, avec - et +
    private void buildRows(List<String> names) {
        for (int i = 0; i < names.size(); i++) {
            if (i != seat) {
                ItemDistributeBinding row = ItemDistributeBinding.inflate(getLayoutInflater(), binding.llRows, false);
                row.tvName.setText(names.get(i));
                int index = i;
                row.btnPlus.setOnClickListener(v -> change(index, 1));
                row.btnMinus.setOnClickListener(v -> change(index, -1));
                binding.llRows.addView(row.getRoot());
                rows[i] = row;
            }
        }
    }

    private int getLeft() {
        int left = total;
        for (int i = 0; i < amounts.length; i++) {
            left = left - amounts[i];
        }
        return left;
    }

    private void change(int index, int delta) {
        int value = amounts[index] + delta;
        if (value < 0 || getLeft() - delta < 0) {
            return;
        }
        amounts[index] = value;
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < rows.length; i++) {
            if (rows[i] != null) {
                rows[i].tvCount.setText(String.valueOf(amounts[i]));
            }
        }
        int left = getLeft();
        binding.tvLeft.setText(getString(R.string.distribute_left, left));
        binding.btnValidate.setEnabled(left == 0 && !sent);
    }

    private void sendAmounts() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < amounts.length; i++) {
            list.add(amounts[i]);
        }
        sent = true;
        viewModel.giveSips(list);
        refresh();
    }

    // le Master a validé la distribution : on revient à la main
    private void checkGame(GamePacket game) {
        if (game != null && game.getType() == EventType.STATE && !game.isDistributing()) {
            NavHostFragment.findNavController(this).popBackStack();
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
