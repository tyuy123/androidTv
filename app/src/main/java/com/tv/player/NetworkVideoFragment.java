package com.tv.player;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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

    private static final String TAG = "TVPlayer_NetVideo";
    
    private EditText etUrl;
    private Button btnPlay;
    private Button btnClear;
    private ListView lvPresetUrls;
    private List<VideoItem> presetUrlList;
    private VideoAdapter presetAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView - 创建网络视频页面");
        
        View view = inflater.inflate(R.layout.fragment_network_video, container, false);
        
        etUrl = view.findViewById(R.id.etUrl);
        btnPlay = view.findViewById(R.id.btnPlay);
        btnClear = view.findViewById(R.id.btnClear);
        lvPresetUrls = view.findViewById(R.id.lvPresetUrls);
        
        initPresetUrls();
        
        presetAdapter = new VideoAdapter(requireContext(), presetUrlList);
        lvPresetUrls.setAdapter(presetAdapter);
        
        btnPlay.setOnClickListener(v -> {
            Log.d(TAG, "用户点击播放按钮");
            playNetworkVideo();
        });
        
        btnClear.setOnClickListener(v -> {
            Log.d(TAG, "用户点击清空按钮");
            etUrl.setText("");
        });
        
        lvPresetUrls.setOnItemClickListener((parent, v, position, id) -> {
            VideoItem item = presetUrlList.get(position);
            Log.i(TAG, "用户选择预置URL: 位置=" + position + ", 名称=" + item.getName() + ", URL=" + item.getPath());
            etUrl.setText(item.getPath());
            playNetworkVideo();
        });
        
        etUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                Log.d(TAG, "输入框获得焦点");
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
        Log.d(TAG, "初始化预置URL列表");
        presetUrlList = new ArrayList<>();
        
        presetUrlList.add(new VideoItem("Big Buck Bunny (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"));
        presetUrlList.add(new VideoItem("Elephants Dream (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Blazes (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Escapes (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Fun (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Joyrides (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4"));
        presetUrlList.add(new VideoItem("For Bigger Meltdowns (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4"));
        presetUrlList.add(new VideoItem("Sintel (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"));
        presetUrlList.add(new VideoItem("Subaru Outback (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4"));
        presetUrlList.add(new VideoItem("Tears of Steel (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"));
        presetUrlList.add(new VideoItem("Volkswagen GTI (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4"));
        presetUrlList.add(new VideoItem("We Are Going On Bullrun (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"));
        presetUrlList.add(new VideoItem("What Car Can You Get (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4"));
        
        presetUrlList.add(new VideoItem("Sintel HLS (多码率)", 
            "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"));
        presetUrlList.add(new VideoItem("Tears of Steel HLS", 
            "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"));
        presetUrlList.add(new VideoItem("Mux HLS 测试", 
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"));
        presetUrlList.add(new VideoItem("Apple HLS 示例 (fMP4)", 
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"));
        
        presetUrlList.add(new VideoItem("Sintel DASH (多码率)", 
            "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"));
        presetUrlList.add(new VideoItem("Bitdash DASH测试", 
            "https://bitdash-a.akamaihd.net/content/MI201109210084_1/m3u8s/f08e80da-bf1d-4e3d-8899-f0f6155f6efa.m3u8"));
        
        Log.d(TAG, "预置URL列表共 " + presetUrlList.size() + " 个");
    }

    private void playNetworkVideo() {
        String url = etUrl.getText().toString().trim();
        
        Log.i(TAG, "=== 准备播放网络视频 ===");
        Log.i(TAG, "  - 输入URL: " + (url.isEmpty() ? "(空)" : url));
        
        if (url.isEmpty()) {
            Log.w(TAG, "URL为空，提示用户");
            Toast.makeText(requireContext(), "请输入视频地址或从下方选择测试视频", Toast.LENGTH_LONG).show();
            return;
        }
        
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            Log.d(TAG, "URL缺少协议，自动添加 https://");
            url = "https://" + url;
            Log.i(TAG, "  - 修正后URL: " + url);
        }
        
        Log.i(TAG, "  - 最终URL: " + url);
        
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, url);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, "网络视频");
        
        Log.d(TAG, "启动 PlayerActivity");
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - 网络视频页面恢复");
        
        if (lvPresetUrls != null && presetUrlList != null && !presetUrlList.isEmpty()) {
            Log.d(TAG, "请求焦点到预置URL列表");
            lvPresetUrls.requestFocus();
        }
    }
}
