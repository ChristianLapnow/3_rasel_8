package com.example.androidexample.friends;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;

import java.util.ArrayList;
import java.util.List;

public class FriendRequestAdapter extends RecyclerView.Adapter<FriendRequestAdapter.VH> {

    public enum Mode { RECEIVED, SENT }

    public interface Listener {
        void onAccept(RequestItem item);
        void onDecline(RequestItem item); // in SENT mode this acts as Cancel
    }

    private final Mode mode;
    private final Listener listener;
    private final List<RequestItem> data = new ArrayList<>();
    private final long currentUserId;

    public FriendRequestAdapter(Mode mode, long currentUserId, Listener listener) {
        this.mode = mode;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setItems(List<RequestItem> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_request, parent, false);
        return new VH(row);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RequestItem item = data.get(position);

        // Determine which name to show (the "other" user)
        String otherName = (mode == Mode.RECEIVED) ? item.senderName : item.recipientName;
        h.tvName.setText(otherName);

        if (mode == Mode.RECEIVED) {
            h.btnAccept.setVisibility(View.VISIBLE);
            h.btnDecline.setText("Decline");
        } else { // SENT
            h.btnAccept.setVisibility(View.GONE);
            h.btnDecline.setText("Cancel");
        }

        h.btnAccept.setOnClickListener(v -> {
            if (listener != null) listener.onAccept(item);
        });
        h.btnDecline.setOnClickListener(v -> {
            if (listener != null) listener.onDecline(item);
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName; Button btnAccept; Button btnDecline;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName    = itemView.findViewById(R.id.tvName);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnDecline= itemView.findViewById(R.id.btnDecline);
        }
    }
}
