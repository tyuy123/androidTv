package com.tv.player.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.tv.player.R;
import com.tv.player.model.VideoItem;

import java.util.List;

public class VideoAdapter extends BaseAdapter {

    private Context context;
    private List<VideoItem> videoList;
    private LayoutInflater inflater;

    public VideoAdapter(Context context, List<VideoItem> videoList) {
        this.context = context;
        this.videoList = videoList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return videoList != null ? videoList.size() : 0;
    }

    @Override
    public VideoItem getItem(int position) {
        return videoList.get(position);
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

        VideoItem item = videoList.get(position);
        holder.tvName.setText(item.getName());
        holder.tvPath.setText(item.getPath());

        return convertView;
    }

    public void updateData(List<VideoItem> newList) {
        this.videoList = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        TextView tvName;
        TextView tvPath;
    }
}
