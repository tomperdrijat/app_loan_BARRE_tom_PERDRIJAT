package com.example.app_loan_barre_tom_perdrijat.ui.lobby;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.example.app_loan_barre_tom_perdrijat.databinding.ItemPlayerBinding;

import java.util.ArrayList;
import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerHolder> {

    private List<String> players = new ArrayList<>();
    private String me;

    // me = pseudo du joueur de ce téléphone, "" côté Master
    public PlayerAdapter(String me) {
        this.me = me;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
        notifyDataSetChanged();
    }

    @Override
    public PlayerHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemPlayerBinding binding = ItemPlayerBinding.inflate(inflater, parent, false);
        return new PlayerHolder(binding);
    }

    @Override
    public void onBindViewHolder(PlayerHolder holder, int position) {
        String pseudo = players.get(position);
        holder.show(pseudo, pseudo.equals(me));
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    static class PlayerHolder extends RecyclerView.ViewHolder {

        private ItemPlayerBinding binding;

        PlayerHolder(ItemPlayerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void show(String pseudo, boolean isMe) {
            String initial = pseudo.substring(0, 1).toUpperCase();
            binding.tvInitial.setText(initial);
            binding.tvPseudo.setText(pseudo);
            if (isMe) {
                binding.tvMe.setVisibility(View.VISIBLE);
            } else {
                binding.tvMe.setVisibility(View.GONE);
            }
        }
    }
}
