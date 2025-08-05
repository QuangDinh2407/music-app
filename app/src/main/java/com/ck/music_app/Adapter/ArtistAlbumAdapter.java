package com.ck.music_app.Adapter;

import android.content.Context;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.ck.music_app.Model.Album;
import com.ck.music_app.Model.ArtistWithAlbums;
import com.ck.music_app.R;

import java.util.List;

public class ArtistAlbumAdapter extends ArrayAdapter<ArtistWithAlbums> {
    private Context context;
    private List<ArtistWithAlbums> data;
    private OnAlbumClickListener onAlbumClickListener;
    private int currentNightMode;

    public interface OnAlbumClickListener {
        void onAlbumClick(Album album, com.ck.music_app.Model.Artist artist);
    }

    public void setOnAlbumClickListener(OnAlbumClickListener listener) {
        this.onAlbumClickListener = listener;
    }

    public ArtistAlbumAdapter(Context context, List<ArtistWithAlbums> data) {
        super(context, 0, data);
        this.context = context;
        this.data = data;
        this.currentNightMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
    }

    public void updateTheme() {
        int newNightMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (currentNightMode != newNightMode) {
            currentNightMode = newNightMode;
            notifyDataSetChanged();
        }
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_artist_albums, parent, false);
            holder = new ViewHolder();
            holder.tvArtistName = convertView.findViewById(R.id.tvArtistName);
            holder.layoutAlbums = convertView.findViewById(R.id.layoutAlbums);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // Cập nhật theme cho item
        convertView.setBackgroundColor(context.getResources().getColor(R.color.background, null));
        holder.tvArtistName.setTextColor(context.getResources().getColor(R.color.textPrimary, null));

        ArtistWithAlbums artistWithAlbums = data.get(position);
        holder.tvArtistName.setText(artistWithAlbums.getArtist().getName());

        // Xóa các view cũ
        holder.layoutAlbums.removeAllViews();

        // Thêm các album vào layoutAlbums
        for (Album album : artistWithAlbums.getAlbums()) {
            View albumView = LayoutInflater.from(context).inflate(R.layout.item_album, holder.layoutAlbums, false);
            ImageView imgAlbumCover = albumView.findViewById(R.id.imgAlbumCover);
            TextView tvAlbumTitle = albumView.findViewById(R.id.tvAlbumTitle);

            // Cập nhật theme cho album item
            tvAlbumTitle.setTextColor(context.getResources().getColor(R.color.textPrimary, null));
            tvAlbumTitle.setText(album.getTitle());

            Glide.with(context)
                    .load(album.getCoverUrl())
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(imgAlbumCover);

            albumView.setOnClickListener(v -> {
                if (onAlbumClickListener != null) {
                    onAlbumClickListener.onAlbumClick(album, artistWithAlbums.getArtist());
                }
            });

            holder.layoutAlbums.addView(albumView);
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvArtistName;
        LinearLayout layoutAlbums;
    }
}