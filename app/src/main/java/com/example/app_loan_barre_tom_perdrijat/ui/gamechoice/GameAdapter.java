package com.example.app_loan_barre_tom_perdrijat.ui.gamechoice;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.model.Game;
import com.example.app_loan_barre_tom_perdrijat.databinding.ItemGameBinding;

import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameHolder> {

    private static final float DISABLED_ALPHA = 0.4f;

    private List<Game> games;
    private View.OnClickListener chooseListener;

    public GameAdapter(List<Game> games, View.OnClickListener chooseListener) {
        this.games = games;
        this.chooseListener = chooseListener;
    }

    @Override
    public GameHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemGameBinding binding = ItemGameBinding.inflate(inflater, parent, false);
        return new GameHolder(binding);
    }

    @Override
    public void onBindViewHolder(GameHolder holder, int position) {
        holder.show(games.get(position), chooseListener);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    static class GameHolder extends RecyclerView.ViewHolder {

        private ItemGameBinding binding;

        GameHolder(ItemGameBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void show(Game game, View.OnClickListener chooseListener) {
            binding.tvName.setText(game.getNameRes());
            binding.tvDesc.setText(game.getDescRes());
            if (game.isAvailable()) {
                showAvailable();
                binding.btnChoose.setOnClickListener(chooseListener);
            } else {
                showSoon();
                binding.btnChoose.setOnClickListener(null);
            }
        }

        private void showAvailable() {
            Context context = binding.getRoot().getContext();
            int green = ContextCompat.getColor(context, R.color.green);
            binding.getRoot().setAlpha(1f);
            binding.getRoot().setStrokeColor(green);
            binding.tvBadge.setText(R.string.game_available);
            binding.tvBadge.setTextColor(green);
            binding.btnChoose.setText(R.string.game_choose);
            binding.btnChoose.setEnabled(true);
        }

        private void showSoon() {
            Context context = binding.getRoot().getContext();
            int border = ContextCompat.getColor(context, R.color.border);
            int gray = ContextCompat.getColor(context, R.color.text_secondary);
            binding.getRoot().setAlpha(DISABLED_ALPHA);
            binding.getRoot().setStrokeColor(border);
            binding.tvBadge.setText(R.string.game_soon);
            binding.tvBadge.setTextColor(gray);
            binding.btnChoose.setText(R.string.game_soon);
            binding.btnChoose.setEnabled(false);
        }
    }
}
