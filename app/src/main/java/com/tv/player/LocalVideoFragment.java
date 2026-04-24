package com.tv.player;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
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

    private static final int PERMISSION_REQUEST_CODE = 1001;
    private ListView lvVideos;
    private TextView tvEmpty;
    private VideoAdapter adapter;
    private List<VideoItem> videoList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_local_video, container, false);
        
        lvVideos = view.findViewById(R.id.lvVideos);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        
        videoList = new ArrayList<>();
        adapter = new VideoAdapter(requireContext(), videoList);
        lvVideos.setAdapter(adapter);
        
        lvVideos.setOnItemClickListener((parent, v, position, id) -> {
            VideoItem item = videoList.get(position);
            playVideo(item);
        });
        
        checkPermissionAndLoadVideos();
        
        return view;
    }

    private void checkPermissionAndLoadVideos() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_VIDEO)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_MEDIA_VIDEO},
                            PERMISSION_REQUEST_CODE);
                } else {
                    loadLocalVideos();
                }
            } else {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                            PERMISSION_REQUEST_CODE);
                } else {
                    loadLocalVideos();
                }
            }
        } else {
            loadLocalVideos();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadLocalVideos();
            } else {
                Toast.makeText(requireContext(), "需要存储权限才能读取视频文件", Toast.LENGTH_LONG).show();
                showEmptyView();
            }
        }
    }

    private void loadLocalVideos() {
        new Thread(() -> {
            List<VideoItem> videos = new ArrayList<>();
            File externalDir = Environment.getExternalStorageDirectory();
            scanDirectory(externalDir, videos);
            
            requireActivity().runOnUiThread(() -> {
                videoList.clear();
                videoList.addAll(videos);
                adapter.updateData(videoList);
                
                if (videoList.isEmpty()) {
                    showEmptyView();
                } else {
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
                scanDirectory(file, videos);
            } else {
                if (isVideoFile(file.getName())) {
                    videos.add(new VideoItem(file));
                }
            }
        }
    }

    private boolean isVideoFile(String fileName) {
        String[] videoExtensions = {".mp4", ".mkv", ".avi", ".mov", ".wmv", ".flv", ".rmvb", ".3gp", ".webm", ".ts"};
        String lowerName = fileName.toLowerCase();
        for (String ext : videoExtensions) {
            if (lowerName.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private void playVideo(VideoItem item) {
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, item.getPath());
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, item.getName());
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
}
