package com.example.androidexample.friends;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;
import com.example.androidexample.userFunctionality.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for showing user search results with a checkmark button
 * to send friend requests.
 */
public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    /** Callback interface for when the user clicks the add (checkmark) button */
    public interface OnAddFriendClick {
        void onAdd(User user);
    }

    private final OnAddFriendClick onAddListener;
    private final List<User> userList = new ArrayList<>();

    /** Constructor */
    public FriendsAdapter(OnAddFriendClick onAddListener) {
        this.onAddListener = onAddListener;
    }

    /** Update list contents */
    public void setItems(List<User> newList) {
        userList.clear();
        if (newList != null) {
            userList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_search, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvUserName.setText(user.name);

        // handle checkmark click
        holder.btnAddFriend.setOnClickListener(v -> {
            if (onAddListener != null) {
                onAddListener.onAdd(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    /** ViewHolder for each user item row */
    static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName;
        ImageButton btnAddFriend;

        FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            btnAddFriend = itemView.findViewById(R.id.btnAddFriend);
        }
    }
}
