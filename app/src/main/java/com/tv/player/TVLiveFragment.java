package com.tv.player;

import android.content.Intent;
import android.os.Bundle;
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

    private ListView lvChannels;
    private TextView tvEmpty;
    private Button btnReset;
    private TVChannelAdapter adapter;
    private List<TVChannel> channelList;
    private ChannelManager channelManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tv_live, container, false);
        
        lvChannels = view.findViewById(R.id.lvChannels);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        btnReset = view.findViewById(R.id.btnReset);
        
        channelManager = ChannelManager.getInstance(requireContext());
        channelList = channelManager.getChannels();
        
        adapter = new TVChannelAdapter(requireContext(), channelList);
        lvChannels.setAdapter(adapter);
        
        lvChannels.setOnItemClickListener((parent, v, position, id) -> {
            TVChannel channel = channelList.get(position);
            playChannel(channel);
        });
        
        btnReset.setOnClickListener(v -> {
            channelManager.resetToDefault();
            channelList = channelManager.getChannels();
            adapter.updateData(channelList);
            Toast.makeText(requireContext(), "已重置频道列表", Toast.LENGTH_SHORT).show();
            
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
            showEmptyView();
        } else {
            hideEmptyView();
        }
        
        return view;
    }

    private void playChannel(TVChannel channel) {
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_URI, channel.getUrl());
        intent.putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, channel.getName());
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
        if (channelList != null) {
            channelList = channelManager.getChannels();
            adapter.updateData(channelList);
            
            if (lvChannels != null && channelList != null && !channelList.isEmpty()) {
                lvChannels.requestFocus();
            }
        }
    }
}
