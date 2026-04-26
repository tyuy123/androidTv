package com.tv.player;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.tv.player.adapter.VideoAdapter;
import com.tv.player.model.VideoItem;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class LocalVideoFragment extends Fragment {

    private static final String TAG = "TVPlayer_LocalVideo";
    private static final int PERMISSION_REQUEST_CODE = 1001;
    
    private ListView lvVideos;
    private TextView tvEmpty;
    private VideoAdapter adapter;
    private List<VideoItem> videoList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView - 创建本地视频页面");
        
        View view = inflater.inflate(R.layout.fragment_local_video, container, false);
        
        lvVideos = view.findViewById(R.id.lvVideos);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        
        videoList = new ArrayList<>();
        adapter = new VideoAdapter(requireContext(), videoList);
        lvVideos.setAdapter(adapter);
        
        lvVideos.setOnItemClickListener((parent, v, position, id) -> {
            VideoItem item = videoList.get(position);
            Log.i(TAG, "用户选择本地视频: 位置=" + position + ", 名称=" + item.getName() + ", 路径=" + item.getPath());
            playVideo(item);
        });
        
        Log.d(TAG, "检查权限并加载视频");
        checkPermissionAndLoadVideos();
        
        return view;
    }

    private void checkPermissionAndLoadVideos() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Log.d(TAG, "Android 6.0+，检查动态权限");
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Log.d(TAG, "Android 13+，使用 READ_MEDIA_VIDEO 权限");
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_VIDEO)
                        != PackageManager.PERMISSION_GRANTED) {
                    Log.i(TAG, "请求 READ_MEDIA_VIDEO 权限");
                    requestPermissions(new String[]{Manifest.permission.READ_MEDIA_VIDEO},
                            PERMISSION_REQUEST_CODE);
                } else {
                    Log.d(TAG, "已有 READ_MEDIA_VIDEO 权限");
                    loadLocalVideos();
                }
            } else {
                Log.d(TAG, "Android 6.0-12，使用 READ_EXTERNAL_STORAGE 权限");
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    Log.i(TAG, "请求 READ_EXTERNAL_STORAGE 权限");
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                            PERMISSION_REQUEST_CODE);
                } else {
                    Log.d(TAG, "已有 READ_EXTERNAL_STORAGE 权限");
                    loadLocalVideos();
                }
            }
        } else {
            Log.d(TAG, "Android 6.0 以下，无需动态权限");
            loadLocalVideos();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.d(TAG, "onRequestPermissionsResult - requestCode=" + requestCode);
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.i(TAG, "权限请求成功");
                loadLocalVideos();
            } else {
                Log.w(TAG, "权限请求被拒绝");
                Toast.makeText(requireContext(), "需要存储权限才能读取视频文件", Toast.LENGTH_LONG).show();
                showEmptyView();
            }
        }
    }

    private void loadLocalVideos() {
        Log.i(TAG, "=== 开始扫描本地视频 ===");
        
        new Thread(() -> {
            List<VideoItem> videos = new ArrayList<>();
            File externalDir = Environment.getExternalStorageDirectory();
            Log.d(TAG, "扫描目录: " + externalDir.getAbsolutePath());
            
            scanDirectory(externalDir, videos);
            
            Log.i(TAG, "扫描完成，共发现 " + videos.size() + " 个视频文件");
            
            requireActivity().runOnUiThread(() -> {
                videoList.clear();
                videoList.addAll(videos);
                adapter.updateData(videoList);
                
                if (videoList.isEmpty()) {
                    Log.w(TAG, "未找到任何视频文件");
                    showEmptyView();
                } else {
                    Log.d(TAG, "显示视频列表");
                    hideEmptyView();
                }
            });
        }).start();
    }

    private void scanDirectory(File directory, List<VideoItem> videos) {
        if (directory == null || !directory.exists()) {
            return;
        }
        
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            if (file.isDirectory()) {
                if (!file.getName().startsWith(".")) {
                    scanDirectory(file, videos);
                }
            } else {
                if (isVideoFile(file.getName())) {
                    videos.add(new VideoItem(file));
                }
            }
        }
    }

    private boolean isVideoFile(String fileName) {
        String[] videoExtensions = {".mp4", ".mkv", ".avi", ".mov", ".wmv", ".flv", ".rmvb", ".3gp", ".webm", ".ts", ".m4v", ".f4v"};
        String lowerName = fileName.toLowerCase();
        for (String ext : videoExtensions) {
            if (lowerName.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private void playVideo(VideoItem item) {
        Log.i(TAG, "=== 准备播放本地视频 ===");
        Log.i(TAG, "  - 视频名称: " + item.getName());
        Log.i(TAG, "  - 视频路径: " + item.getPath());
        
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, item.getPath());
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, item.getName());
        
        Log.d(TAG, "启动 PlayerActivity");
        startActivity(intent);
    }

    private void showEmptyView() {
        lvVideos.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void hideEmptyView() {
        lvVideos.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - 本地视频页面恢复");
    }
}
