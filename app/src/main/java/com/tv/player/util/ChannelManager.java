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
        
        defaultChannels.add(new TVChannel("CCTV-1 综合", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225831/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-2 财经", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225832/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-3 综艺", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225833/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-4 中文国际", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225834/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-5 体育", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225835/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-6 电影", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225836/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-7 国防军事", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225837/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-8 电视剧", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225838/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-9 纪录", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225839/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-10 科教", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225840/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-11 戏曲", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225841/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-12 社会与法", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225842/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-13 新闻", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225843/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-14 少儿", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225844/index.m3u8", "央视"));
        defaultChannels.add(new TVChannel("CCTV-15 音乐", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225845/index.m3u8", "央视"));
        
        defaultChannels.add(new TVChannel("湖南卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225846/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("浙江卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225847/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("江苏卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225848/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("北京卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225849/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("东方卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225850/index.m3u8", "卫视"));
        
        defaultChannels.add(new TVChannel("广东卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225851/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("山东卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225852/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("天津卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225853/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("重庆卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225854/index.m3u8", "卫视"));
        defaultChannels.add(new TVChannel("安徽卫视", "http://39.135.34.150:8080/000000001001/PLTV/88888888/224/3221225855/index.m3u8", "卫视"));
        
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
