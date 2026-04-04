package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.database.entity.ChatGroup;
import com.example.travelling.utils.Utils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ChatGroupAdapter extends RecyclerView.Adapter<ChatGroupAdapter.ChatGroupViewHolder> {
    private final Context context;
    private List<ChatGroup> groups;
    private OnChatGroupActionListener listener;

    public interface OnChatGroupActionListener {
        void onOpenGroup(ChatGroup group);
    }

    public ChatGroupAdapter(Context context, List<ChatGroup> groups) {
        this.context = context;
        this.groups = groups != null ? groups : new ArrayList<>();
    }

    public void setOnChatGroupActionListener(OnChatGroupActionListener listener) {
        this.listener = listener;
    }

    public void updateData(List<ChatGroup> newGroups) {
        this.groups = newGroups != null ? newGroups : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChatGroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_group, parent, false);
        return new ChatGroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatGroupViewHolder holder, int position) {
        holder.bind(groups.get(position));
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    class ChatGroupViewHolder extends RecyclerView.ViewHolder {
        private final TextView textGroupName;
        private final TextView textGroupDescription;
        private final TextView textInviteCode;
        private final TextView textCreatedAt;
        private final MaterialButton btnOpenGroup;

        ChatGroupViewHolder(@NonNull View itemView) {
            super(itemView);
            textGroupName = itemView.findViewById(R.id.textGroupName);
            textGroupDescription = itemView.findViewById(R.id.textGroupDescription);
            textInviteCode = itemView.findViewById(R.id.textInviteCode);
            textCreatedAt = itemView.findViewById(R.id.textCreatedAt);
            btnOpenGroup = itemView.findViewById(R.id.btnOpenGroup);

            itemView.setOnClickListener(v -> openCurrentGroup());
            btnOpenGroup.setOnClickListener(v -> openCurrentGroup());
        }

        private void openCurrentGroup() {
            if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onOpenGroup(groups.get(getAdapterPosition()));
            }
        }

        void bind(ChatGroup group) {
            textGroupName.setText(group.getName());
            textGroupDescription.setText(
                    group.getDescription() == null || group.getDescription().trim().isEmpty()
                            ? "Nhom chat rieng cho thanh vien."
                            : group.getDescription()
            );
            textInviteCode.setText("Ma moi: " + group.getInviteCode());
            textCreatedAt.setText("Tao luc " + Utils.formatDateTime(group.getCreatedAt()));
        }
    }
}
