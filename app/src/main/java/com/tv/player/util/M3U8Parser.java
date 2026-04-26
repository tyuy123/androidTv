package com.tv.player.util;

import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class M3U8Parser {

    private static final String TAG = "TVPlayer_M3U8Parser";
    
    public static class M3U8Track {
        public int bandwidth;
        public int width;
        public int height;
        public String codec;
        public String resolution;
        public String url;
        public String audioGroup;
        public String subtitleGroup;
        public String frameRate;
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (width > 0 && height > 0) {
                sb.append(width).append("x").append(height);
            }
            if (bandwidth > 0) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(String.format("%.1f Mbps", bandwidth / 1000000.0f));
            }
            if (codec != null && !codec.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(codec);
            }
            return sb.length() > 0 ? sb.toString() : "未知轨道";
        }
    }
    
    public static class M3U8AudioTrack {
        public String groupId;
        public String name;
        public String language;
        public boolean isDefault;
        public boolean isAutoSelect;
        public String url;
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (name != null) sb.append(name);
            if (language != null && !language.isEmpty()) {
                sb.append(" (").append(language).append(")");
            }
            return sb.toString();
        }
    }
    
    public static class M3U8Info {
        public boolean isMasterPlaylist;
        public boolean isMediaPlaylist;
        public String originalUrl;
        public String baseUrl;
        public List<M3U8Track> videoTracks = new ArrayList<>();
        public List<M3U8AudioTrack> audioTracks = new ArrayList<>();
        public int targetDuration;
        public int mediaSequence;
        public List<String> segmentUrls = new ArrayList<>();
        public String errorMessage;
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (isMasterPlaylist) {
                sb.append("主播放列表 (Master Playlist)\n");
                sb.append("视频轨道数: ").append(videoTracks.size()).append("\n");
                sb.append("音频轨道数: ").append(audioTracks.size()).append("\n");
                for (int i = 0; i < videoTracks.size(); i++) {
                    M3U8Track track = videoTracks.get(i);
                    sb.append("  视频 ").append(i + 1).append(": ").append(track.toString()).append("\n");
                }
            } else if (isMediaPlaylist) {
                sb.append("媒体播放列表 (Media Playlist)\n");
                sb.append("目标时长: ").append(targetDuration).append("s\n");
                sb.append("媒体序列: ").append(mediaSequence).append("\n");
                sb.append("分片数: ").append(segmentUrls.size()).append("\n");
            }
            return sb.toString();
        }
    }
    
    public static boolean isM3U8Url(String url) {
        if (url == null) return false;
        String lowerUrl = url.toLowerCase();
        return lowerUrl.endsWith(".m3u8") || 
               lowerUrl.contains(".m3u8?") ||
               lowerUrl.contains("/m3u8");
    }
    
    public static String getBaseUrl(String url) {
        if (url == null) return "";
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash > 0) {
            return url.substring(0, lastSlash + 1);
        }
        return "";
    }
    
    public static String resolveUrl(String baseUrl, String relativeUrl) {
        if (relativeUrl == null) return null;
        
        if (relativeUrl.startsWith("http://") || relativeUrl.startsWith("https://")) {
            return relativeUrl;
        }
        
        if (relativeUrl.startsWith("//")) {
            return "https:" + relativeUrl;
        }
        
        if (baseUrl == null || baseUrl.isEmpty()) {
            return relativeUrl;
        }
        
        if (relativeUrl.startsWith("/")) {
            try {
                URL url = new URL(baseUrl);
                String protocol = url.getProtocol();
                String host = url.getHost();
                int port = url.getPort();
                String portStr = (port > 0 && port != 80 && port != 443) ? ":" + port : "";
                return protocol + "://" + host + portStr + relativeUrl;
            } catch (Exception e) {
                Log.e(TAG, "解析URL失败: " + e.getMessage());
                return baseUrl + relativeUrl;
            }
        }
        
        while (relativeUrl.startsWith("../")) {
            relativeUrl = relativeUrl.substring(3);
            if (baseUrl.endsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            int lastSlash = baseUrl.lastIndexOf('/');
            if (lastSlash > 0) {
                baseUrl = baseUrl.substring(0, lastSlash + 1);
            }
        }
        
        if (relativeUrl.startsWith("./")) {
            relativeUrl = relativeUrl.substring(2);
        }
        
        return baseUrl + relativeUrl;
    }
    
    public static M3U8Info parse(String content, String originalUrl) {
        M3U8Info info = new M3U8Info();
        info.originalUrl = originalUrl;
        info.baseUrl = getBaseUrl(originalUrl);
        
        if (content == null || content.isEmpty()) {
            info.errorMessage = "内容为空";
            return info;
        }
        
        String[] lines = content.split("\n");
        boolean isExtM3U = false;
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            
            if (line.isEmpty() || line.startsWith("#") && !line.startsWith("#EXT")) {
                continue;
            }
            
            if (line.equals("#EXTM3U")) {
                isExtM3U = true;
                continue;
            }
            
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                info.isMasterPlaylist = true;
                M3U8Track track = parseStreamInf(line);
                
                if (i + 1 < lines.length) {
                    String nextLine = lines[i + 1].trim();
                    if (!nextLine.startsWith("#") && !nextLine.isEmpty()) {
                        track.url = resolveUrl(info.baseUrl, nextLine);
                    }
                }
                
                if (track.url != null) {
                    info.videoTracks.add(track);
                }
                continue;
            }
            
            if (line.startsWith("#EXT-X-MEDIA:")) {
                M3U8AudioTrack audioTrack = parseMedia(line);
                if (audioTrack.url == null) {
                    audioTrack.url = info.originalUrl;
                }
                info.audioTracks.add(audioTrack);
                continue;
            }
            
            if (line.startsWith("#EXT-X-TARGETDURATION:")) {
                info.isMediaPlaylist = true;
                try {
                    info.targetDuration = Integer.parseInt(line.substring("#EXT-X-TARGETDURATION:".length()));
                } catch (NumberFormatException e) {
                    Log.w(TAG, "解析 TARGETDURATION 失败: " + line);
                }
                continue;
            }
            
            if (line.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                info.isMediaPlaylist = true;
                try {
                    info.mediaSequence = Integer.parseInt(line.substring("#EXT-X-MEDIA-SEQUENCE:".length()));
                } catch (NumberFormatException e) {
                    Log.w(TAG, "解析 MEDIA-SEQUENCE 失败: " + line);
                }
                continue;
            }
            
            if (!line.startsWith("#") && !line.isEmpty()) {
                info.isMediaPlaylist = true;
                String segmentUrl = resolveUrl(info.baseUrl, line);
                info.segmentUrls.add(segmentUrl);
            }
        }
        
        if (!isExtM3U) {
            Log.w(TAG, "不是有效的 M3U8 文件（缺少 #EXTM3U 标记）");
        }
        
        Log.d(TAG, "解析完成: " + info.toString().replace("\n", ", "));
        return info;
    }
    
    private static M3U8Track parseStreamInf(String line) {
        M3U8Track track = new M3U8Track();
        
        Pattern bandwidthPattern = Pattern.compile("BANDWIDTH=(\\d+)");
        Matcher bandwidthMatcher = bandwidthPattern.matcher(line);
        if (bandwidthMatcher.find()) {
            try {
                track.bandwidth = Integer.parseInt(bandwidthMatcher.group(1));
            } catch (NumberFormatException e) {
                Log.w(TAG, "解析 BANDWIDTH 失败: " + bandwidthMatcher.group(1));
            }
        }
        
        Pattern resolutionPattern = Pattern.compile("RESOLUTION=(\\d+)x(\\d+)");
        Matcher resolutionMatcher = resolutionPattern.matcher(line);
        if (resolutionMatcher.find()) {
            try {
                track.width = Integer.parseInt(resolutionMatcher.group(1));
                track.height = Integer.parseInt(resolutionMatcher.group(2));
                track.resolution = track.width + "x" + track.height;
            } catch (NumberFormatException e) {
                Log.w(TAG, "解析 RESOLUTION 失败: " + resolutionMatcher.group(0));
            }
        }
        
        Pattern codecPattern = Pattern.compile("CODECS=\"([^\"]+)\"");
        Matcher codecMatcher = codecPattern.matcher(line);
        if (codecMatcher.find()) {
            track.codec = codecMatcher.group(1);
        }
        
        Pattern frameRatePattern = Pattern.compile("FRAME-RATE=([\\d.]+)");
        Matcher frameRateMatcher = frameRatePattern.matcher(line);
        if (frameRateMatcher.find()) {
            track.frameRate = frameRateMatcher.group(1);
        }
        
        Pattern audioPattern = Pattern.compile("AUDIO=\"([^\"]+)\"");
        Matcher audioMatcher = audioPattern.matcher(line);
        if (audioMatcher.find()) {
            track.audioGroup = audioMatcher.group(1);
        }
        
        Pattern subtitlePattern = Pattern.compile("SUBTITLES=\"([^\"]+)\"");
        Matcher subtitleMatcher = subtitlePattern.matcher(line);
        if (subtitleMatcher.find()) {
            track.subtitleGroup = subtitleMatcher.group(1);
        }
        
        return track;
    }
    
    private static M3U8AudioTrack parseMedia(String line) {
        M3U8AudioTrack track = new M3U8AudioTrack();
        
        Pattern typePattern = Pattern.compile("TYPE=AUDIO");
        Matcher typeMatcher = typePattern.matcher(line);
        if (!typeMatcher.find()) {
            return track;
        }
        
        Pattern groupPattern = Pattern.compile("GROUP-ID=\"([^\"]+)\"");
        Matcher groupMatcher = groupPattern.matcher(line);
        if (groupMatcher.find()) {
            track.groupId = groupMatcher.group(1);
        }
        
        Pattern namePattern = Pattern.compile("NAME=\"([^\"]+)\"");
        Matcher nameMatcher = namePattern.matcher(line);
        if (nameMatcher.find()) {
            track.name = nameMatcher.group(1);
        }
        
        Pattern languagePattern = Pattern.compile("LANGUAGE=\"([^\"]+)\"");
        Matcher languageMatcher = languagePattern.matcher(line);
        if (languageMatcher.find()) {
            track.language = languageMatcher.group(1);
        }
        
        Pattern defaultPattern = Pattern.compile("DEFAULT=YES");
        Matcher defaultMatcher = defaultPattern.matcher(line);
        track.isDefault = defaultMatcher.find();
        
        Pattern autoPattern = Pattern.compile("AUTOSELECT=YES");
        Matcher autoMatcher = autoPattern.matcher(line);
        track.isAutoSelect = autoMatcher.find();
        
        Pattern uriPattern = Pattern.compile("URI=\"([^\"]+)\"");
        Matcher uriMatcher = uriPattern.matcher(line);
        if (uriMatcher.find()) {
            track.url = uriMatcher.group(1);
        }
        
        return track;
    }
    
    public static interface M3U8ParseCallback {
        void onSuccess(M3U8Info info);
        void onError(String error);
    }
    
    public static void parseUrlAsync(final String url, final M3U8ParseCallback callback) {
        new Thread(() -> {
            try {
                String content = fetchUrl(url);
                if (content == null) {
                    callback.onError("无法获取 M3U8 内容");
                    return;
                }
                M3U8Info info = parse(content, url);
                if (info.errorMessage != null) {
                    callback.onError(info.errorMessage);
                } else {
                    callback.onSuccess(info);
                }
            } catch (Exception e) {
                Log.e(TAG, "解析 M3U8 URL 失败", e);
                callback.onError(e.getMessage());
            }
        }).start();
    }
    
    private static String fetchUrl(String urlString) throws IOException {
        Log.d(TAG, "获取 URL: " + urlString);
        URL url = new URL(urlString);
        URLConnection connection = url.openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(15000);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        connection.setRequestProperty("Accept", "*/*");
        
        try (InputStream inputStream = connection.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"))) {
            
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            
            Log.d(TAG, "获取内容长度: " + content.length() + " 字符");
            return content.toString();
        }
    }
}
