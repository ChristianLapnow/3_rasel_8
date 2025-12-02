package com.example.androidexample.lobby;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;
import com.example.androidexample.friends.FriendRow;

import java.util.ArrayList;
import java.util.List;

public class GroupSelectAdapter extends RecyclerView.Adapter<GroupSelectAdapter.ViewHolder> {

    public interface OnFriendSelectedListener {
        void onFriendToggled(FriendRow friend);
    }

    private List<FriendRow> friends = new ArrayList<>();
    private final OnFriendSelectedListener listener;

    public GroupSelectAdapter(OnFriendSelectedListener listener) {
        this.listener = listener;
    }

    public void setItems(List<FriendRow> items) {
        this.friends = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GroupSelectAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_select, parent, false); // ✅ custom layout
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupSelectAdapter.ViewHolder holder, int position) {
        FriendRow friend = friends.get(position);
        holder.checkBox.setText(friend.name);
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(false);
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onFriendToggled(friend));
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        public ViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.friend_checkbox); // ✅ your custom checkbox ID
        }
    }
}
