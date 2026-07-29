package com.asmara.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private RecyclerView rvLeaderboard;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private LeaderboardAdapter adapter;
    private List<PlayerScore> playerList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        rvLeaderboard = findViewById(R.id.rvLeaderboard);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));
        playerList = new ArrayList<>();
        adapter = new LeaderboardAdapter(playerList);
        rvLeaderboard.setAdapter(adapter);

        fetchLeaderboardData();
    }

    private void fetchLeaderboardData() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        // Penting: Gunakan URL eksplisit karena database ada di region asia-southeast1
        DatabaseReference usersRef = FirebaseDatabase.getInstance("https://asmara-44eec-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("users");
        
        // Order by total_xp
        Query query = usersRef.orderByChild("total_xp").limitToLast(50); // Fetch top 50

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                playerList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                        PlayerScore player = userSnapshot.getValue(PlayerScore.class);
                        if (player != null) {
                            playerList.add(player);
                        }
                    }
                    
                    // Firebase returns ascending order by default, so we reverse it
                    Collections.reverse(playerList);
                    
                    adapter.notifyDataSetChanged();
                    
                    if (playerList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        // Tembakkan Konfeti!
                        ConfettiView confettiView = findViewById(R.id.confetti_view_leaderboard);
                        if (confettiView != null) {
                            confettiView.startConfetti();
                        }
                    }
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                }
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(LeaderboardActivity.this, "Gagal memuat papan peringkat: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
