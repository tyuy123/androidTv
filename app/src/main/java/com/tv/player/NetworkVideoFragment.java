package com.tv.player;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tv.player.adapter.VideoAdapter;
import com.tv.player.model.VideoItem;

import java.util.ArrayList;
import java.util.List;

public class NetworkVideoFragment extends Fragment {

    private EditText etUrl;
    private Button btnPlay;
    private Button btnClear;
    private ListView lvPresetUrls;
    private List<VideoItem> presetUrlList;
    private VideoAdapter presetAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_network_video, container, false);
        
        etUrl = view.findViewById(R.id.etUrl);
        btnPlay = view.findViewById(R.id.btnPlay);
        btnClear = view.findViewById(R.id.btnClear);
        lvPresetUrls = view.findViewById(R.id.lvPresetUrls);
        
        initPresetUrls();
        
        presetAdapter = new VideoAdapter(requireContext(), presetUrlList);
        lvPresetUrls.setAdapter(presetAdapter);
        
        btnPlay.setOnClickListener(v -> playNetworkVideo());
        btnClear.setOnClickListener(v -> etUrl.setText(""));
        
        lvPresetUrls.setOnItemClickListener((parent, v, position, id) -> {
            VideoItem item = presetUrlList.get(position);
            etUrl.setText(item.getPath());
            playNetworkVideo();
        });
        
        etUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.02f).scaleY(1.02f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });
        
        btnPlay.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });
        
        btnClear.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });
        
        return view;
    }

    private void initPresetUrls() {
        presetUrlList = new ArrayList<>();
        
        presetUrlList.add(new VideoItem("Big Buck Bunny (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"));
        presetUrlList.add(new VideoItem("Elephant Dream (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Blazes (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Escapes (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Fun (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Joyrides (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Meltdowns (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4"));
        presetUrlList.add(new VideoItem("Sintel (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"));
        presetUrlList.add(new VideoItem("Subaru Outback On Street (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4"));
        presetUrlList.add(new VideoItem("Tears of Steel (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"));
        presetUrlList.add(new VideoItem("Volkswagen GTI Review (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4"));
        presetUrlList.add(new VideoItem("We Are Going On Bullrun (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"));
        presetUrlList.add(new VideoItem("What Care Can Do (测试视频)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4"));
        
        presetUrlList.add(new VideoItem("HLS 测试流 (Big Buck Bunny)", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"));
        presetUrlList.add(new VideoItem("DASH 测试流", "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"));
        presetUrlList.add(new VideoItem("Apple HLS 测试流", "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"));
    }

    private void playNetworkVideo() {
        String url = etUrl.getText().toString().trim();
        
        if (url.isEmpty()) {
            Toast.makeText(requireContext(), "请输入视频地址或从下方选择测试视频", Toast.LENGTH_LONG).show();
            return;
        }
        
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, url);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, "网络视频");
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (lvPresetUrls != null && presetUrlList != null && !presetUrlList.isEmpty()) {
            lvPresetUrls.requestFocus();
        }
    }
}
