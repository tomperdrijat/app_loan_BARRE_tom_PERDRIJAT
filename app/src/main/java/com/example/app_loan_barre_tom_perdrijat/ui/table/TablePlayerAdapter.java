package com.example.app_loan_barre_tom_perdrijat.ui.table;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.databinding.ItemTablePlayerBinding;
import com.example.app_loan_barre_tom_perdrijat.engine.Player;

import java.util.ArrayList;
import java.util.List;

public class TablePlayerAdapter extends RecyclerView.Adapter<TablePlayerAdapter.PlayerHolder> {

    private List<Player> players = new ArrayList<>();
    private int active = -1;

    // active = indice du joueur dont c'est le tour, surligné en vert
    public void setPlayers(List<Player> players, int active) {
        this.players = players;
        this.active = active;
        notifyDataSetChanged();
    }

    @Override
    public PlayerHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemTablePlayerBinding binding = ItemTablePlayerBinding.inflate(inflater, parent, false);
        return new PlayerHolder(binding);
    }

    @Override
    public void onBindViewHolder(PlayerHolder holder, int position) {
        holder.show(players.get(position), position == active);
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    static class PlayerHolder extends RecyclerView.ViewHolder {

        private ItemTablePlayerBinding binding;

        PlayerHolder(ItemTablePlayerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void show(Player player, boolean isActive) {
            Context context = binding.getRoot().getContext();
            binding.tvName.setText(player.getName());
            binding.tvSips.setText(context.getString(R.string.table_sips, player.getSips()));
            int color = ContextCompat.getColor(context, R.color.border);
            if (isActive) {
                color = ContextCompat.getColor(context, R.color.green);
            }
            binding.getRoot().setStrokeColor(color);
        }
    }
}
