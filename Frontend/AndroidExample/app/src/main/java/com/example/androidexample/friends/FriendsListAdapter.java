package com.example.androidexample.friends;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;

import java.util.ArrayList;
import java.util.List;

public class FriendsListAdapter extends RecyclerView.Adapter<FriendsListAdapter.VH> {

    public interface Listener {
        void onDelete(FriendRow row, int position);
    }

    private final Listener listener;
    private final List<FriendRow> data = new ArrayList<>();

    public FriendsListAdapter(Listener l) {
        this.listener = l;
    }

    public void setItems(List<FriendRow> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    public void removeAt(int position) {
        if (position < 0 || position >= data.size()) return;
        data.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        FriendRow row = data.get(pos);

        // Debug line – see exactly what avatarUrl string you're getting
        android.util.Log.d("FriendsListAdapter",
                "Binding friend name=" + row.name + " avatar=" + row.avatar);

        h.name.setText(row.name);
        setAvatarImage(h.avatar, row.avatar);

        h.remove.setOnClickListener(v -> {
            int adapterPos = h.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            FriendRow r = data.get(adapterPos); // re-read in case positions shifted
            if (listener != null) {
                listener.onDelete(r, adapterPos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    /**
     * Same mapping logic as your welcome screen.
     * `avatar` here is whatever `avatarUrl` string the backend saved:
     * "avatar1", "avatar2", "avatar3", "avatar4", ...
     */
    private void setAvatarImage(ImageView avatarView, String avatar) {
        if (avatar == null || avatar.isEmpty()) {
            // backend didn't send an avatarUrl; choose what you want to do here
            android.util.Log.w("FriendsListAdapter",
                    "setAvatarImage: avatar is null/empty for this friend");
            avatarView.setImageResource(R.drawable.avatar1); // or clear / return
            return;
        }

        switch (avatar) {
            case "avatar2":
                avatarView.setImageResource(R.drawable.avatar2);
                break;
            case "avatar3":
                avatarView.setImageResource(R.drawable.avatar3);
                break;
            case "avatar4":
                avatarView.setImageResource(R.drawable.avatar4);
                break;
            default:
                avatarView.setImageResource(R.drawable.avatar1);
                break;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name;
        ImageButton remove;
        ImageView avatar;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvFriendName);
            remove = itemView.findViewById(R.id.btnRemove);
            avatar = itemView.findViewById(R.id.ivFriendAvatar);
        }
    }
}
