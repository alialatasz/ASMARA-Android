package com.asmara.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder> {

    private final List<PlayerScore> playerList;

    public LeaderboardAdapter(List<PlayerScore> playerList) {
        this.playerList = playerList;
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LeaderboardViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(
                        R.layout.item_leaderboard, parent, false
                )
        );
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int position) {
        holder.bind(playerList.get(position), position + 1);
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    static class LeaderboardViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRank, tvName, tvLevel, tvScore;

        LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvName = itemView.findViewById(R.id.tvName);
            tvLevel = itemView.findViewById(R.id.tvLevel);
            tvScore = itemView.findViewById(R.id.tvScore);
        }

        void bind(PlayerScore player, int rank) {
            tvRank.setText(String.valueOf(rank));
            tvName.setText(player.getNama() != null ? player.getNama() : "Pemain Misterius");
            tvLevel.setText(player.getTitle() != null ? player.getTitle() : "Pemula");
            tvScore.setText(String.valueOf(player.getTotal_xp()));

            // Styling colors based on rank
            if (rank == 1) {
                tvRank.setBackgroundTintList(itemView.getContext().getResources().getColorStateList(R.color.accent_yellow, null));
                tvRank.setTextColor(itemView.getContext().getResources().getColor(R.color.primary_dark, null));
            } else if (rank == 2) {
                tvRank.setBackgroundTintList(itemView.getContext().getResources().getColorStateList(android.R.color.darker_gray, null));
                tvRank.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white, null));
            } else if (rank == 3) {
                tvRank.setBackgroundTintList(itemView.getContext().getResources().getColorStateList(android.R.color.holo_orange_dark, null));
                tvRank.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white, null));
            } else {
                tvRank.setBackgroundTintList(itemView.getContext().getResources().getColorStateList(R.color.off_white, null));
                tvRank.setTextColor(itemView.getContext().getResources().getColor(R.color.primary_dark, null));
            }
        }
    }
}
