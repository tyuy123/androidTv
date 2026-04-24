package com.tv.player;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

public class NetworkVideoFragment extends Fragment {

    private EditText etUrl;
    private Button btnPlay;
    private List<String> urlHistory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_network_video, container, false);
        
        etUrl = view.findViewById(R.id.etUrl);
        btnPlay = view.findViewById(R.id.btnPlay);
        
        urlHistory = new ArrayList<>();
        
        btnPlay.setOnClickListener(v -> playNetworkVideo());
        
        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            playNetworkVideo();
            return true;
        });
        
        return view;
    }

    private void playNetworkVideo() {
        String url = etUrl.getText().toString().trim();
        
        if (url.isEmpty()) {
            Toast.makeText(requireContext(), "请输入视频地址", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        
        urlHistory.add(url);
        if (urlHistory.size() > 10) {
            urlHistory.remove(0);
        }
        
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, url);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, "网络视频");
        startActivity(intent);
    }
}
