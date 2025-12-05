package com.example.androidexample.lobby;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatCheckBox;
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
                .inflate(R.layout.item_friend_select, parent, false);   // MUST match your XML filename
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupSelectAdapter.ViewHolder holder, int position) {
        FriendRow friend = friends.get(position);

        // Prevent old listeners from firing
        holder.checkBox.setOnCheckedChangeListener(null);

        // Set the friend name text
        holder.checkBox.setText(friend.name);

        // Set checked state (or default)
        holder.checkBox.setChecked(false);  // change if your FriendRow tracks selection

        // Handle user toggles
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            listener.onFriendToggled(friend);
        });
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        AppCompatCheckBox checkBox;   // <-- IMPORTANT: AppCompatCheckBox, not CheckBox

        public ViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.friend_checkbox);
        }
    }
}
