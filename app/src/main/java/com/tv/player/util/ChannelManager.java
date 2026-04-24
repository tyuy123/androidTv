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

    private static final String TAG = "ChannelManager";
    private static final String CHANNEL_FILE = "tv_channels.json";
    private static ChannelManager instance;
    private Context context;
    private List<TVChannel> channels;

    private ChannelManager(Context context) {
        this.context = context.getApplicationContext();
        this.channels = loadChannels();
        if (channels == null || channels.isEmpty()) {
            channels = getDefaultChannels();
            saveChannels();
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
        
        defaultChannels.add(new TVChannel("Apple HLS 测试流", "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8", "测试流"));
        defaultChannels.add(new TVChannel("Mux HLS 测试流", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", "测试流"));
        defaultChannels.add(new TVChannel("Big Buck Bunny HLS", "https://test-streams.mux.dev/pts_shift/master.m3u8", "测试流"));
        defaultChannels.add(new TVChannel("DASH 测试流", "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd", "测试流"));
        defaultChannels.add(new TVChannel("Sintel (MP4)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4", "测试流"));
        defaultChannels.add(new TVChannel("Tears of Steel (MP4)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4", "测试流"));
        
        defaultChannels.add(new TVChannel("Big Buck Bunny", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "开源视频"));
        defaultChannels.add(new TVChannel("Elephants Dream", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", "开源视频"));
        defaultChannels.add(new TVChannel("For Bigger Blazes", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", "开源视频"));
        defaultChannels.add(new TVChannel("For Bigger Escapes", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4", "开源视频"));
        defaultChannels.add(new TVChannel("For Bigger Fun", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4", "开源视频"));
        defaultChannels.add(new TVChannel("For Bigger Joyrides", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4", "开源视频"));
        
        defaultChannels.add(new TVChannel("4K 测试流 (Sintel)", "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8", "高清测试"));
        defaultChannels.add(new TVChannel("高清测试流", "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8", "高清测试"));
        defaultChannels.add(new TVChannel("多码率测试流", "https://bitdash-a.akamaihd.net/content/MI201109210084_1/m3u8s/f08e80da-bf1d-4e3d-8899-f0f6155f6efa.m3u8", "高清测试"));
        
        defaultChannels.add(new TVChannel("Shaka Player 演示", "https://storage.googleapis.com/shaka-demo-assets/angel-one-hls/hls.m3u8", "演示视频"));
        defaultChannels.add(new TVChannel("Sintel HLS", "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8", "演示视频"));
        defaultChannels.add(new TVChannel("Tears of Steel HLS", "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8", "演示视频"));
        
        return defaultChannels;
    }

    public List<TVChannel> getChannels() {
        return channels;
    }

    public void addChannel(TVChannel channel) {
        if (channels == null) {
            channels = new ArrayList<>();
        }
        channels.add(channel);
        saveChannels();
    }

    public void removeChannel(TVChannel channel) {
        if (channels != null) {
            channels.remove(channel);
            saveChannels();
        }
    }

    public void resetToDefault() {
        channels = getDefaultChannels();
        saveChannels();
    }

    private List<TVChannel> loadChannels() {
        File file = new File(context.getFilesDir(), CHANNEL_FILE);
        if (!file.exists()) {
            return null;
        }
        
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis)) {
            Type listType = new TypeToken<List<TVChannel>>() {}.getType();
            return new Gson().fromJson(reader, listType);
        } catch (IOException e) {
            Log.e(TAG, "Failed to load channels", e);
            return null;
        }
    }

    private void saveChannels() {
        File file = new File(context.getFilesDir(), CHANNEL_FILE);
        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos)) {
            new Gson().toJson(channels, writer);
        } catch (IOException e) {
            Log.e(TAG, "Failed to save channels", e);
        }
    }
}
