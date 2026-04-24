package com.tv.player;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_VIDEO_URI = "video_uri";
    public static final String EXTRA_VIDEO_TITLE = "video_title";

    private PlayerView playerView;
    private ExoPlayer player;
    private ProgressBar progressBar;
    private TextView tvError;
    private TextView tvTitle;
    private String videoUri;
    private String videoTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        playerView = findViewById(R.id.playerView);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvTitle = findViewById(R.id.tvTitle);

        videoUri = getIntent().getStringExtra(EXTRA_VIDEO_URI);
        videoTitle = getIntent().getStringExtra(EXTRA_VIDEO_TITLE);

        if (videoTitle != null && !videoTitle.isEmpty()) {
            tvTitle.setText(videoTitle);
            tvTitle.setVisibility(View.VISIBLE);
        }

        if (videoUri == null || videoUri.isEmpty()) {
            showError(getString(R.string.error_playback));
            return;
        }

        initializePlayer();
    }

    private void initializePlayer() {
        progressBar.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                Player.Listener.super.onPlaybackStateChanged(state);
                switch (state) {
                    case Player.STATE_READY:
                        progressBar.setVisibility(View.GONE);
                        break;
                    case Player.STATE_ENDED:
                        Toast.makeText(PlayerActivity.this, "播放完成", Toast.LENGTH_SHORT).show();
                        break;
                    case Player.STATE_BUFFERING:
                        progressBar.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                Player.Listener.super.onPlayerError(error);
                progressBar.setVisibility(View.GONE);
                showError(getString(R.string.error_playback) + ": " + error.getMessage());
            }
        });

        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(videoUri));
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (player != null) {
            player.play();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            player.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (player != null) {
            player.stop();
        }
    }
}
