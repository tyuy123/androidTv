package com.tv.player.util;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tv.player.model.TVChannel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ChannelManager {

    private static final String TAG = "TVPlayer_ChannelMgr";
    private static final String CHANNEL_FILE = "tv_channels.json";
    private static ChannelManager instance;
    private Context context;
    private List<TVChannel> channels;

    private ChannelManager(Context context) {
        this.context = context.getApplicationContext();
        Log.d(TAG, "初始化 ChannelManager");
        this.channels = loadChannels();
        if (channels == null || channels.isEmpty()) {
            Log.d(TAG, "使用默认频道列表");
            channels = getDefaultChannels();
            saveChannels();
        } else {
            Log.d(TAG, "已加载 " + channels.size() + " 个频道");
        }
    }

    public static synchronized ChannelManager getInstance(Context context) {
        if (instance == null) {
            instance = new ChannelManager(context);
        }
        return instance;
    }

    private List<TVChannel> getDefaultChannels() {
        List<TVChannel> defaultChannels = new ArrayList<>();
        
        defaultChannels.add(new TVChannel("Big Buck Bunny (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("Elephants Dream (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("Sintel (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("Tears of Steel (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("For Bigger Blazes (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("For Bigger Escapes (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("For Bigger Fun (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("For Bigger Joyrides (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("For Bigger Meltdowns (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("Subaru Outback (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("Volkswagen GTI (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("We Are Going On Bullrun (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("What Car Can You Get (MP4)", 
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4", 
            "Google开源视频"));
        
        defaultChannels.add(new TVChannel("Sintel HLS (多码率)", 
            "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8", 
            "HLS测试流"));
        
        defaultChannels.add(new TVChannel("Tears of Steel HLS", 
            "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8", 
            "HLS测试流"));
        
        defaultChannels.add(new TVChannel("Mux HLS 测试", 
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", 
            "HLS测试流"));
        
        defaultChannels.add(new TVChannel("Apple HLS 示例 (fMP4)", 
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8", 
            "HLS测试流"));
        
        defaultChannels.add(new TVChannel("Big Buck Bunny HLS", 
            "https://test-streams.mux.dev/pts_shift/master.m3u8", 
            "HLS测试流"));
        
        defaultChannels.add(new TVChannel("Shaka Player HLS演示", 
            "https://storage.googleapis.com/shaka-demo-assets/angel-one-hls/hls.m3u8", 
            "HLS测试流"));
        
        defaultChannels.add(new TVChannel("Sintel DASH (多码率)", 
            "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd", 
            "DASH测试流"));
        
        defaultChannels.add(new TVChannel("Bitdash DASH测试", 
            "https://bitdash-a.akamaihd.net/content/MI201109210084_1/m3u8s/f08e80da-bf1d-4e3d-8899-f0f6155f6efa.m3u8", 
            "DASH测试流"));
        
        Log.d(TAG, "默认频道列表共 " + defaultChannels.size() + " 个频道");
        return defaultChannels;
    }

    public List<TVChannel> getChannels() {
        Log.d(TAG, "获取频道列表: " + (channels != null ? channels.size() : 0) + " 个频道");
        return channels;
    }

    public void addChannel(TVChannel channel) {
        if (channels == null) {
            channels = new ArrayList<>();
        }
        channels.add(channel);
        Log.d(TAG, "添加新频道: " + channel.getName());
        saveChannels();
    }

    public void removeChannel(TVChannel channel) {
        if (channels != null) {
            channels.remove(channel);
            Log.d(TAG, "移除频道: " + channel.getName());
            saveChannels();
        }
    }

    public void resetToDefault() {
        Log.d(TAG, "重置为默认频道列表");
        channels = getDefaultChannels();
        saveChannels();
    }

    private List<TVChannel> loadChannels() {
        File file = new File(context.getFilesDir(), CHANNEL_FILE);
        if (!file.exists()) {
            Log.d(TAG, "频道文件不存在，将使用默认列表");
            return null;
        }
        
        Log.d(TAG, "从文件加载频道: " + file.getAbsolutePath());
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis)) {
            Type listType = new TypeToken<List<TVChannel>>() {}.getType();
            List<TVChannel> loaded = new Gson().fromJson(reader, listType);
            Log.d(TAG, "加载了 " + (loaded != null ? loaded.size() : 0) + " 个频道");
            return loaded;
        } catch (IOException e) {
            Log.e(TAG, "加载频道失败", e);
            return null;
        }
    }

    private void saveChannels() {
        File file = new File(context.getFilesDir(), CHANNEL_FILE);
        Log.d(TAG, "保存频道到: " + file.getAbsolutePath());
        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos)) {
            new Gson().toJson(channels, writer);
            Log.d(TAG, "保存了 " + (channels != null ? channels.size() : 0) + " 个频道");
        } catch (IOException e) {
            Log.e(TAG, "保存频道失败", e);
        }
    }
}
