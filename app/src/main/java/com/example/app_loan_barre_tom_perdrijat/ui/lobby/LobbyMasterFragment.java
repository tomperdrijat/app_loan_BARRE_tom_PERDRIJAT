package com.example.app_loan_barre_tom_perdrijat.ui.lobby;

import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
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
import com.example.app_loan_barre_tom_perdrijat.data.network.GameServer;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentLobbyMasterBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.profile.ProfileViewModel;
import com.example.app_loan_barre_tom_perdrijat.ui.table.GameMasterViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.List;

public class LobbyMasterFragment extends Fragment {

    private static final int QR_SIZE = 600;

    private FragmentLobbyMasterBinding binding;
    private LobbyMasterViewModel viewModel;
    private PlayerAdapter adapter = new PlayerAdapter("");

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLobbyMasterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyMasterViewModel.class);
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        binding.rvPlayers.setAdapter(adapter);
        if (!viewModel.isRunning()) {
            viewModel.startServer(profileViewModel.getProfile().getValue().getPseudo());
        }
        showAddress();

        viewModel.getPlayers().observe(getViewLifecycleOwner(), players -> showPlayers(players));
        viewModel.getFailed().observe(getViewLifecycleOwner(), failed -> {
            if (failed) {
                Toast.makeText(requireContext(), R.string.lobby_server_error, Toast.LENGTH_LONG).show();
            }
        });
        binding.btnQuit.setOnClickListener(v -> askQuit());
        binding.btnStart.setOnClickListener(v -> startGame());

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                askQuit();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }

    // le Master reste en paysage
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

    private void showAddress() {
        String ip = viewModel.getIp();
        if (ip == null) {
            binding.tvIp.setText(R.string.lobby_no_network);
            binding.ivQr.setVisibility(View.INVISIBLE);
            return;
        }
        String address = ip + ":" + GameServer.PORT;
        binding.tvIp.setText(address);
        binding.ivQr.setImageBitmap(makeQr("ws://" + address));
    }

    private void showPlayers(List<String> players) {
        adapter.setPlayers(players);
        String count = getString(R.string.lobby_count, players.size(), GameServer.MAX_PLAYERS);
        binding.tvCount.setText(count);
        boolean enough = players.size() >= GameServer.MIN_PLAYERS;
        binding.btnStart.setEnabled(enough);
        if (enough) {
            binding.tvMin.setVisibility(View.INVISIBLE);
        } else {
            binding.tvMin.setVisibility(View.VISIBLE);
        }
    }

    private Bitmap makeQr(String text) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE);
            int[] pixels = new int[QR_SIZE * QR_SIZE];
            for (int y = 0; y < QR_SIZE; y++) {
                for (int x = 0; x < QR_SIZE; x++) {
                    pixels[y * QR_SIZE + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(QR_SIZE, QR_SIZE, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, QR_SIZE, 0, 0, QR_SIZE, QR_SIZE);
            return bitmap;
        } catch (WriterException e) {
            return null;
        }
    }

    // le Master lance la manche avec les joueurs connectés
    private void startGame() {
        GameMasterViewModel gameViewModel = new ViewModelProvider(requireActivity()).get(GameMasterViewModel.class);
        boolean started = gameViewModel.startGame(viewModel.getServer());
        if (started) {
            NavHostFragment.findNavController(this).navigate(R.id.action_lobby_master_to_launch);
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
        viewModel.stopServer();
        NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
    }
}
