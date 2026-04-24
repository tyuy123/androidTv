package com.tv.player;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private CardView cardLocalVideo;
    private CardView cardNetworkVideo;
    private CardView cardTVLive;
    private FrameLayout contentContainer;

    private LocalVideoFragment localVideoFragment;
    private NetworkVideoFragment networkVideoFragment;
    private TVLiveFragment tvLiveFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initListeners();
        
        cardLocalVideo.requestFocus();
    }

    private void initViews() {
        cardLocalVideo = findViewById(R.id.cardLocalVideo);
        cardNetworkVideo = findViewById(R.id.cardNetworkVideo);
        cardTVLive = findViewById(R.id.cardTVLive);
        contentContainer = findViewById(R.id.contentContainer);

        localVideoFragment = new LocalVideoFragment();
        networkVideoFragment = new NetworkVideoFragment();
        tvLiveFragment = new TVLiveFragment();
    }

    private void initListeners() {
        cardLocalVideo.setOnClickListener(v -> showFragment(localVideoFragment));
        cardNetworkVideo.setOnClickListener(v -> showFragment(networkVideoFragment));
        cardTVLive.setOnClickListener(v -> showFragment(tvLiveFragment));

        cardLocalVideo.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });

        cardNetworkVideo.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });

        cardTVLive.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });
    }

    private void showFragment(Fragment fragment) {
        contentContainer.setVisibility(View.VISIBLE);
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        
        if (!fragment.isAdded()) {
            transaction.add(R.id.contentContainer, fragment);
        }
        
        transaction.hide(localVideoFragment);
        transaction.hide(networkVideoFragment);
        transaction.hide(tvLiveFragment);
        transaction.show(fragment);
        transaction.commit();
    }

    @Override
    public void onBackPressed() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.getFragments().size() > 0 && contentContainer.getVisibility() == View.VISIBLE) {
            contentContainer.setVisibility(View.GONE);
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.hide(localVideoFragment);
            transaction.hide(networkVideoFragment);
            transaction.hide(tvLiveFragment);
            transaction.commit();
            cardLocalVideo.requestFocus();
        } else {
            super.onBackPressed();
        }
    }
}
