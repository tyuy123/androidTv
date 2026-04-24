package com.tv.player.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.tv.player.R;
import com.tv.player.model.TVChannel;

import java.util.List;

public class TVChannelAdapter extends BaseAdapter {

    private Context context;
    private List<TVChannel> channelList;
    private LayoutInflater inflater;

    public TVChannelAdapter(Context context, List<TVChannel> channelList) {
        this.context = context;
        this.channelList = channelList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return channelList != null ? channelList.size() : 0;
    }

    @Override
    public TVChannel getItem(int position) {
        return channelList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_video_list, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tvName);
            holder.tvPath = convertView.findViewById(R.id.tvPath);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        TVChannel channel = channelList.get(position);
        holder.tvName.setText(channel.getName());
        if (channel.getCategory() != null && !channel.getCategory().isEmpty()) {
            holder.tvPath.setText(channel.getCategory());
        } else {
            holder.tvPath.setText(channel.getUrl());
        }

        return convertView;
    }

    public void updateData(List<TVChannel> newList) {
        this.channelList = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        TextView tvName;
        TextView tvPath;
    }
}
