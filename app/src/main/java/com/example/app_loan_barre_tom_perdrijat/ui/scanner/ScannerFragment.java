package com.example.app_loan_barre_tom_perdrijat.ui.scanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.network.PlayerClient;
import com.example.app_loan_barre_tom_perdrijat.databinding.FragmentScannerBinding;
import com.example.app_loan_barre_tom_perdrijat.ui.lobby.LobbyClientViewModel;
import com.example.app_loan_barre_tom_perdrijat.ui.profile.ProfileViewModel;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;

public class ScannerFragment extends Fragment {

    private static final String URL_START = "ws://";
    private static final int SCAN_DELAY = 2000;

    private FragmentScannerBinding binding;
    private LobbyClientViewModel viewModel;
    private ProfileViewModel profileViewModel;
    private ActivityResultLauncher<String> permissionLauncher;
    private long lastScan = 0;
    private boolean connecting = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> showCamera(granted));
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentScannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LobbyClientViewModel.class);
        profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        viewModel.leave();
        binding.bvScanner.setStatusText("");
        binding.bvScanner.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                handleScan(result.getText());
            }
        });

        viewModel.getStatus().observe(getViewLifecycleOwner(), status -> checkStatus(status));
        binding.btnCancel.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).popBackStack();
        });
        binding.btnAllow.setOnClickListener(v -> askCamera());

        if (!hasCamera()) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    // le joueur reste en portrait
    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        showCamera(hasCamera());
    }

    @Override
    public void onPause() {
        super.onPause();
        binding.bvScanner.pause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private boolean hasCamera() {
        int state = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA);
        return state == PackageManager.PERMISSION_GRANTED;
    }

    private void showCamera(boolean granted) {
        if (binding == null) {
            return;
        }
        if (granted) {
            binding.bvScanner.setVisibility(View.VISIBLE);
            binding.llDenied.setVisibility(View.GONE);
            binding.bvScanner.resume();
        } else {
            binding.bvScanner.setVisibility(View.GONE);
            binding.llDenied.setVisibility(View.VISIBLE);
        }
    }

    // après deux refus Android ne redemande plus : on ouvre les réglages de l'app
    private void askCamera() {
        if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", requireContext().getPackageName(), null));
        startActivity(intent);
    }

    // le scanner renvoie le même QR plusieurs fois, on attend un peu entre deux lectures
    private void handleScan(String text) {
        long now = System.currentTimeMillis();
        if (text == null || connecting || now - lastScan < SCAN_DELAY) {
            return;
        }
        lastScan = now;
        if (!text.startsWith(URL_START)) {
            Toast.makeText(requireContext(), R.string.scanner_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        connecting = true;
        String pseudo = profileViewModel.getProfile().getValue().getPseudo();
        viewModel.connect(text, pseudo);
    }

    private void checkStatus(int status) {
        if (status == PlayerClient.CONNECTED) {
            NavHostFragment.findNavController(this).navigate(R.id.action_scanner_to_lobby_client);
        } else if (status == PlayerClient.FULL) {
            showError(R.string.table_full);
        } else if (status == PlayerClient.FAILED || status == PlayerClient.CLOSED) {
            showError(R.string.connect_failed);
        }
    }

    private void showError(int message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
        connecting = false;
        viewModel.leave();
    }
}
