package com.ck.music_app.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ck.music_app.Model.Playlist;
import com.ck.music_app.R;

import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {
    private Context context;
    private List<Playlist> playlists;
    private OnPlaylistListener listener;

    public interface OnPlaylistListener {
        void onPlaylistClick(Playlist playlist);
        void onEditClick(Playlist playlist);
        void onDeleteClick(Playlist playlist);
        void onPlaylistLongClick(Playlist playlist, View view, int position);
    }

    public PlaylistAdapter(Context context, List<Playlist> playlists, OnPlaylistListener listener) {
        this.context = context;
        this.playlists = playlists;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_playlist, parent, false);
        return new PlaylistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        Playlist playlist = playlists.get(position);
        
        // Set playlist name
        holder.tvPlaylistName.setText(playlist.getName());
        
        // Set song count
        int songCount = (playlist.getSongIds() != null) ? playlist.getSongIds().size() : 0;
        holder.tvSongCount.setText(songCount + " bài hát");

        // Load playlist cover image
        Glide.with(context)
            .load(playlist.getCoverUrl())
            .placeholder(R.drawable.love)
            .error(R.drawable.love)
            .into(holder.imgPlaylist);
        
        // Click listener for the whole item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlaylistClick(playlist);
            }
        });

        // Long click listener for context menu
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onPlaylistLongClick(playlist, v, position);
                return true;
            }
            return false;
        });

        // Click listener for more options button
        holder.btnMore.setOnClickListener(v -> showPopupMenu(v, playlist));
    }

    private void showPopupMenu(View view, Playlist playlist) {
        PopupMenu popup = new PopupMenu(context, view);
        popup.getMenuInflater().inflate(R.menu.playlist_options_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_edit) {
                if (listener != null) {
                    listener.onEditClick(playlist);
                }
                return true;
            } else if (itemId == R.id.menu_delete) {
                if (listener != null) {
                    listener.onDeleteClick(playlist);
                }
                return true;
            }
            return false;
        });

        popup.show();
    }

    @Override
    public int getItemCount() {
        return playlists.size();
    }

    public void setPlaylists(List<Playlist> playlists) {
        this.playlists = playlists;
        notifyDataSetChanged();
    }

    static class PlaylistViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPlaylist;
        TextView tvPlaylistName;
        TextView tvSongCount;
        ImageView btnMore;

        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPlaylist = itemView.findViewById(R.id.imgPlaylist);
            tvPlaylistName = itemView.findViewById(R.id.tvPlaylistName);
            tvSongCount = itemView.findViewById(R.id.tvSongCount);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}
