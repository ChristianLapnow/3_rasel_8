package com.example.androidexample;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class FriendsListAdapter extends RecyclerView.Adapter<FriendsListAdapter.VH> {

    public interface Listener { void onDelete(FriendRow row, int position); }

    private final Listener listener;
    private final List<FriendRow> data = new ArrayList<>();

    public FriendsListAdapter(Listener l) { this.listener = l; }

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

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        h.name.setText(data.get(pos).name);

        h.remove.setOnClickListener(v -> {
            int adapterPos = h.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            FriendRow row = data.get(adapterPos);      // re-read in case positions shifted
            if (listener != null) {
                listener.onDelete(row, adapterPos);
            }
        });
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name; ImageButton remove;
        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvFriendName);
            remove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
