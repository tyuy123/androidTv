package com.tv.player;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tv.player.adapter.TVChannelAdapter;
import com.tv.player.model.TVChannel;
import com.tv.player.util.ChannelManager;

import java.util.List;

public class TVLiveFragment extends Fragment {

    private static final String TAG = "TVPlayer_TVLive";
    
    private ListView lvChannels;
    private TextView tvEmpty;
    private Button btnReset;
    private TVChannelAdapter adapter;
    private List<TVChannel> channelList;
    private ChannelManager channelManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView - 创建电视直播页面");
        
        View view = inflater.inflate(R.layout.fragment_tv_live, container, false);
        
        lvChannels = view.findViewById(R.id.lvChannels);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        btnReset = view.findViewById(R.id.btnReset);
        
        Log.d(TAG, "获取 ChannelManager 实例");
        channelManager = ChannelManager.getInstance(requireContext());
        channelList = channelManager.getChannels();
        
        Log.i(TAG, "频道列表数量: " + (channelList != null ? channelList.size() : 0));
        
        adapter = new TVChannelAdapter(requireContext(), channelList);
        lvChannels.setAdapter(adapter);
        
        lvChannels.setOnItemClickListener((parent, v, position, id) -> {
            TVChannel channel = channelList.get(position);
            Log.i(TAG, "用户选择频道: 位置=" + position + ", 名称=" + channel.getName() + ", URL=" + channel.getUrl());
            playChannel(channel);
        });
        
        btnReset.setOnClickListener(v -> {
            Log.i(TAG, "用户点击重置频道列表");
            channelManager.resetToDefault();
            channelList = channelManager.getChannels();
            adapter.updateData(channelList);
            Toast.makeText(requireContext(), "已重置频道列表，共 " + channelList.size() + " 个频道", Toast.LENGTH_LONG).show();
            Log.i(TAG, "重置后频道数量: " + channelList.size());
            
            if (channelList == null || channelList.isEmpty()) {
                showEmptyView();
            } else {
                hideEmptyView();
            }
        });
        
        btnReset.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start();
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        });
        
        if (channelList == null || channelList.isEmpty()) {
            Log.w(TAG, "频道列表为空，显示空视图");
            showEmptyView();
        } else {
            Log.d(TAG, "显示频道列表");
            hideEmptyView();
        }
        
        return view;
    }

    private void playChannel(TVChannel channel) {
        Log.i(TAG, "=== 准备播放频道 ===");
        Log.i(TAG, "  - 频道名称: " + channel.getName());
        Log.i(TAG, "  - 频道URL: " + channel.getUrl());
        Log.i(TAG, "  - 频道分类: " + (channel.getCategory() != null ? channel.getCategory() : "未分类"));
        
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, channel.getUrl());
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, channel.getName());
        
        Log.d(TAG, "启动 PlayerActivity");
        startActivity(intent);
    }

    private void showEmptyView() {
        lvChannels.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void hideEmptyView() {
        lvChannels.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - 电视直播页面恢复");
        
        if (channelList != null) {
            Log.d(TAG, "刷新频道列表");
            channelList = channelManager.getChannels();
            adapter.updateData(channelList);
            
            if (lvChannels != null && channelList != null && !channelList.isEmpty()) {
                Log.d(TAG, "请求焦点到频道列表");
                lvChannels.requestFocus();
            }
        }
    }
}
