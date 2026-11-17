package com.example.app_loan_barre_tom_perdrijat.ui.lobby;

import android.content.pm.ActivityInfo;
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
import com.example.app_loan_barre_tom_perdrijat.data.network.GameServer;
import com.example.app_loan_barre_tom_perdrijat.data.network.PlayerClient;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentLobbyClientBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.profile.ProfileViewModel;

import java.util.List;

public class LobbyClientFragment extends Fragment {

    private FragmentLobbyClientBinding binding;
    private LobbyClientViewModel viewModel;
    private PlayerAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLobbyClientBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyClientViewModel.class);
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        adapter = new PlayerAdapter(profileViewModel.getProfile().getValue().getPseudo());
        binding.rvPlayers.setAdapter(adapter);

        viewModel.getPlayers().observe(getViewLifecycleOwner(), players -> showPlayers(players));
        viewModel.getHost().observe(getViewLifecycleOwner(), host -> {
            binding.tvTable.setText(getString(R.string.client_table, host));
        });
        viewModel.getStatus().observe(getViewLifecycleOwner(), status -> checkStatus(status));
        viewModel.getGame().observe(getViewLifecycleOwner(), packet -> checkGame(packet));
        binding.btnLeave.setOnClickListener(v -> leaveTable());

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                leaveTable();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    // le joueur reste en portrait
    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void showPlayers(List<String> players) {
        adapter.setPlayers(players);
        String count = getString(R.string.lobby_count, players.size(), GameServer.MAX_PLAYERS);
        binding.tvCount.setText(count);
    }

    private void checkStatus(int status) {
        if (status == PlayerClient.FULL) {
            Toast.makeText(requireContext(), R.string.table_full, Toast.LENGTH_LONG).show();
            leaveTable();
        } else if (status == PlayerClient.CLOSED || status == PlayerClient.FAILED) {
            Toast.makeText(requireContext(), R.string.table_closed, Toast.LENGTH_LONG).show();
            leaveTable();
        }
    }

    // le Master lance la manche : on passe à la distribution des cartes
    private void checkGame(GamePacket packet) {
        if (packet != null && packet.getType() == EventType.GAME_START) {
            NavHostFragment.findNavController(this).navigate(R.id.action_lobby_client_to_deal);
        }
    }

    private void leaveTable() {
        viewModel.leave();
        NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
    }
}
