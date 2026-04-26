package com.tv.player;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.TrackGroup;
import androidx.media3.common.Tracks;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter;
import androidx.media3.ui.PlayerView;

import com.tv.player.util.M3U8Parser;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlayerActivity extends AppCompatActivity {

    private static final String TAG = "TVPlayer_Player";
    
    public static final String EXTRA_VIDEO_URI = "video_uri";
    public static final String EXTRA_VIDEO_TITLE = "video_title";

    private PlayerView playerView;
    private ExoPlayer player;
    private ProgressBar progressBar;
    private TextView tvError;
    private TextView tvTitle;
    private String videoUri;
    private String videoTitle;
    private long playerStartTime;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        Log.d(TAG, "=== PlayerActivity onCreate ===");
        
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
        
        playerView = findViewById(R.id.playerView);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvTitle = findViewById(R.id.tvTitle);

        videoUri = getIntent().getStringExtra(EXTRA_VIDEO_URI);
        videoTitle = getIntent().getStringExtra(EXTRA_VIDEO_TITLE);
        
        Log.i(TAG, "收到播放请求:");
        Log.i(TAG, "  - 标题: " + (videoTitle != null ? videoTitle : "无标题"));
        Log.i(TAG, "  - URL: " + (videoUri != null ? videoUri : "null"));
        
        if (videoUri == null || videoUri.isEmpty()) {
            Log.e(TAG, "错误: 视频URL为空!");
            showError(getString(R.string.error_playback) + ": 视频地址为空");
            return;
        }

        if (videoTitle != null && !videoTitle.isEmpty()) {
            tvTitle.setText(videoTitle);
            tvTitle.setVisibility(View.VISIBLE);
        }
        
        playerStartTime = System.currentTimeMillis();
        
        if (M3U8Parser.isM3U8Url(videoUri)) {
            Log.i(TAG, "检测到 HLS (M3U8) 格式");
            parseAndPlayM3U8();
        } else {
            Log.i(TAG, "检测到普通视频格式");
            initializePlayer(videoUri);
        }
    }
    
    private void parseAndPlayM3U8() {
        Log.i(TAG, "=== 开始解析 M3U8 ===");
        Log.i(TAG, "  - URL: " + videoUri);
        
        M3U8Parser.parseUrlAsync(videoUri, new M3U8Parser.M3U8ParseCallback() {
            @Override
            public void onSuccess(M3U8Parser.M3U8Info info) {
                mainHandler.post(() -> {
                    Log.i(TAG, "=== M3U8 解析成功 ===");
                    Log.i(TAG, info.toString());
                    
                    if (info.isMasterPlaylist && info.videoTracks.size() > 0) {
                        Log.i(TAG, "这是主播放列表，包含 " + info.videoTracks.size() + " 个视频轨道");
                        for (int i = 0; i < info.videoTracks.size(); i++) {
                            M3U8Parser.M3U8Track track = info.videoTracks.get(i);
                            Log.i(TAG, "  轨道 " + (i + 1) + ": " + track);
                        }
                        
                        M3U8Parser.M3U8Track selectedTrack = selectBestTrack(info.videoTracks);
                        Log.i(TAG, "选择播放: " + selectedTrack);
                        
                        if (selectedTrack.url != null) {
                            initializePlayer(selectedTrack.url);
                        } else {
                            Log.w(TAG, "轨道没有独立URL，使用原始URL");
                            initializePlayer(videoUri);
                        }
                    } else {
                        Log.i(TAG, "这是媒体播放列表，直接播放");
                        initializePlayer(videoUri);
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                mainHandler.post(() -> {
                    Log.w(TAG, "M3U8 解析失败: " + error + "，尝试直接播放");
                    initializePlayer(videoUri);
                });
            }
        });
    }
    
    private M3U8Parser.M3U8Track selectBestTrack(List<M3U8Parser.M3U8Track> tracks) {
        if (tracks == null || tracks.isEmpty()) return null;
        
        for (M3U8Parser.M3U8Track track : tracks) {
            if (track.width >= 1920 || track.bandwidth >= 4000000) {
                return track;
            }
        }
        
        for (M3U8Parser.M3U8Track track : tracks) {
            if (track.width >= 1280 || track.bandwidth >= 2000000) {
                return track;
            }
        }
        
        return tracks.get(0);
    }

    private void initializePlayer(String url) {
        Log.d(TAG, "=== 初始化播放器 ===");
        Log.d(TAG, "  - URL: " + url);
        
        progressBar.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);

        try {
            Log.d(TAG, "  - 创建 ExoPlayer 实例...");
            
            DefaultBandwidthMeter bandwidthMeter = new DefaultBandwidthMeter.Builder(this)
                    .setInitialBitrateEstimate(5_000_000)
                    .build();
            
            HttpDataSource.Factory httpDataSourceFactory = new DefaultHttpDataSource.Factory()
                    .setUserAgent("Mozilla/5.0 (Linux; Android 14; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .setAllowCrossProtocolRedirects(true)
                    .setConnectTimeoutMs(15000)
                    .setReadTimeoutMs(30000);
            
            MediaSource.Factory mediaSourceFactory = new DefaultMediaSourceFactory(this)
                    .setDataSourceFactory(httpDataSourceFactory);
            
            DefaultRenderersFactory renderersFactory = new DefaultRenderersFactory(this)
                    .setEnableDecoderFallback(true)
                    .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER);
            
            player = new ExoPlayer.Builder(this, renderersFactory)
                    .setMediaSourceFactory(mediaSourceFactory)
                    .setBandwidthMeter(bandwidthMeter)
                    .build();
            
            playerView.setPlayer(player);
            Log.d(TAG, "  - ExoPlayer 创建成功");

            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int state) {
                    Player.Listener.super.onPlaybackStateChanged(state);
                    
                    String stateName = getPlaybackStateName(state);
                    long elapsed = System.currentTimeMillis() - playerStartTime;
                    Log.i(TAG, "[状态变化] " + stateName + " (耗时: " + elapsed + "ms)");
                    
                    switch (state) {
                        case Player.STATE_READY:
                            Log.i(TAG, "[准备完成] 播放器已就绪");
                            Log.i(TAG, "  - 时长: " + formatDuration(player.getDuration()));
                            Log.i(TAG, "  - 当前位置: " + formatDuration(player.getCurrentPosition()));
                            Log.i(TAG, "  - 缓冲位置: " + formatDuration(player.getBufferedPosition()));
                            progressBar.setVisibility(View.GONE);
                            break;
                        case Player.STATE_ENDED:
                            Log.i(TAG, "[播放结束] 视频播放完成");
                            Toast.makeText(PlayerActivity.this, "播放完成", Toast.LENGTH_SHORT).show();
                            break;
                        case Player.STATE_BUFFERING:
                            Log.d(TAG, "[缓冲中] 正在缓冲数据...");
                            progressBar.setVisibility(View.VISIBLE);
                            break;
                        case Player.STATE_IDLE:
                            Log.d(TAG, "[空闲] 播放器处于空闲状态");
                            break;
                    }
                }

                @Override
                public void onPlayWhenReadyChanged(boolean playWhenReady, int reason) {
                    Player.Listener.super.onPlayWhenReadyChanged(playWhenReady, reason);
                    Log.d(TAG, "[播放状态] playWhenReady=" + playWhenReady + ", reason=" + reason);
                }

                @Override
                public void onIsPlayingChanged(boolean isPlaying) {
                    Player.Listener.super.onIsPlayingChanged(isPlaying);
                    Log.i(TAG, "[播放中] isPlaying=" + isPlaying);
                }

                @Override
                public void onPlayerError(PlaybackException error) {
                    Player.Listener.super.onPlayerError(error);
                    progressBar.setVisibility(View.GONE);
                    
                    long elapsed = System.currentTimeMillis() - playerStartTime;
                    Log.e(TAG, "=== 播放错误 ===");
                    Log.e(TAG, "  - 耗时: " + elapsed + "ms");
                    Log.e(TAG, "  - 错误类型: " + error.getErrorCodeName());
                    Log.e(TAG, "  - 错误代码: " + error.errorCode);
                    Log.e(TAG, "  - 错误消息: " + error.getMessage());
                    
                    if (error.getCause() != null) {
                        Log.e(TAG, "  - 原因: " + error.getCause().toString());
                        if (error.getCause().getCause() != null) {
                            Log.e(TAG, "  - 根本原因: " + error.getCause().getCause().toString());
                        }
                    }
                    
                    String detailedError = getDetailedErrorMessage(error);
                    Log.e(TAG, "  - 详细信息: " + detailedError);
                    
                    showError("播放失败: " + detailedError);
                }

                @Override
                public void onTracksChanged(Tracks tracks) {
                    Player.Listener.super.onTracksChanged(tracks);
                    Log.d(TAG, "[轨道变化] 轨道信息:");
                    
                    List<Tracks.Group> groups = tracks.getGroups();
                    for (int i = 0; i < groups.size(); i++) {
                        Tracks.Group group = groups.get(i);
                        TrackGroup trackGroup = group.getMediaTrackGroup();
                        
                        Log.d(TAG, "  轨道组 " + i + ":");
                        for (int j = 0; j < trackGroup.length; j++) {
                            Format format = trackGroup.getFormat(j);
                            String trackType = getTrackType(format);
                            Log.d(TAG, "    - " + trackType + ": " + format);
                            if (format.sampleMimeType != null) {
                                Log.d(TAG, "      MIME: " + format.sampleMimeType);
                            }
                            if (format.width > 0 && format.height > 0) {
                                Log.d(TAG, "      分辨率: " + format.width + "x" + format.height);
                            }
                            if (format.bitrate > 0) {
                                Log.d(TAG, "      码率: " + format.bitrate + " bps");
                            }
                            if (format.frameRate > 0) {
                                Log.d(TAG, "      帧率: " + format.frameRate + " fps");
                            }
                        }
                    }
                }

                @Override
                public void onMediaItemTransition(MediaItem mediaItem, int reason) {
                    Player.Listener.super.onMediaItemTransition(mediaItem, reason);
                    if (mediaItem != null && mediaItem.localConfiguration != null) {
                        Log.i(TAG, "[媒体切换] 切换到: " + mediaItem.localConfiguration.uri);
                    }
                }
            });

            Log.d(TAG, "  - 创建 MediaItem...");
            Uri uri = Uri.parse(url);
            
            MediaItem.Builder mediaItemBuilder = new MediaItem.Builder()
                    .setUri(uri);
            
            if (M3U8Parser.isM3U8Url(url)) {
                mediaItemBuilder.setMimeType("application/vnd.apple.mpegurl");
            }
            
            MediaItem mediaItem = mediaItemBuilder.build();
            Log.d(TAG, "  - MediaItem URI: " + uri);

            Log.d(TAG, "  - 设置媒体项...");
            player.setMediaItem(mediaItem);
            
            Log.d(TAG, "  - 准备播放器...");
            player.prepare();
            
            Log.d(TAG, "  - 开始播放...");
            player.play();
            
            Log.i(TAG, "=== 播放器初始化完成，等待播放 ===");
            
        } catch (Exception e) {
            Log.e(TAG, "=== 初始化播放器时发生异常 ===", e);
            showError("初始化播放器失败: " + e.getMessage());
        }
    }

    private String getPlaybackStateName(int state) {
        switch (state) {
            case Player.STATE_IDLE:
                return "STATE_IDLE (空闲)";
            case Player.STATE_BUFFERING:
                return "STATE_BUFFERING (缓冲中)";
            case Player.STATE_READY:
                return "STATE_READY (就绪)";
            case Player.STATE_ENDED:
                return "STATE_ENDED (结束)";
            default:
                return "UNKNOWN (" + state + ")";
        }
    }

    private String getTrackType(Format format) {
        if (format.sampleMimeType == null) {
            return "未知类型";
        }
        if (format.sampleMimeType.startsWith("video/")) {
            return "视频轨道";
        }
        if (format.sampleMimeType.startsWith("audio/")) {
            return "音频轨道";
        }
        if (format.sampleMimeType.startsWith("text/")) {
            return "字幕轨道";
        }
        return "其他轨道";
    }

    private String getDetailedErrorMessage(PlaybackException error) {
        String msg = "";
        switch (error.errorCode) {
            case PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND:
                msg = "文件未找到，请检查URL是否正确";
                break;
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED:
                msg = "网络连接失败，请检查网络";
                break;
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT:
                msg = "网络连接超时";
                break;
            case PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS:
                msg = "HTTP请求错误，服务器返回错误状态码";
                break;
            case PlaybackException.ERROR_CODE_DECODER_INIT_FAILED:
                msg = "解码器初始化失败，视频格式可能不支持";
                break;
            case PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED:
                msg = "解码器查询失败";
                break;
            case PlaybackException.ERROR_CODE_DECODING_FAILED:
                msg = "解码失败，视频格式可能不支持";
                break;
            case PlaybackException.ERROR_CODE_REMOTE_ERROR:
                msg = "远程错误";
                break;
            case PlaybackException.ERROR_CODE_TIMEOUT:
                msg = "操作超时";
                break;
            case PlaybackException.ERROR_CODE_UNSPECIFIED:
            default:
                msg = error.getMessage() != null ? error.getMessage() : "未知错误";
                break;
        }
        return msg + " (错误码: " + error.errorCode + ")";
    }

    private String formatDuration(long durationMs) {
        if (durationMs == C.TIME_UNSET) {
            return "未设置 (可能是直播流)";
        }
        long seconds = durationMs / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        seconds = seconds % 60;
        minutes = minutes % 60;
        
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%d:%02d", minutes, seconds);
        }
    }

    private void showError(String message) {
        Log.e(TAG, "显示错误: " + message);
        progressBar.setVisibility(View.GONE);
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart - 恢复播放");
        if (player != null) {
            player.play();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop - 暂停播放");
        if (player != null) {
            player.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "=== onDestroy - 释放播放器 ===");
        
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
        
        if (player != null) {
            player.release();
            player = null;
            Log.d(TAG, "播放器已释放");
        }
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed - 用户返回");
        super.onBackPressed();
        if (player != null) {
            player.stop();
        }
    }
}
