package com.example.travelling.adapters;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.database.entity.ChatMessage;
import com.example.travelling.utils.Utils;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class ChatMessageAdapter extends RecyclerView.Adapter<ChatMessageAdapter.ChatMessageViewHolder> {
    private final Context context;
    private final int currentUserId;
    private List<ChatMessage> messages;

    public ChatMessageAdapter(Context context, int currentUserId) {
        this.context = context;
        this.currentUserId = currentUserId;
        this.messages = new ArrayList<>();
    }

    public void updateData(List<ChatMessage> newMessages) {
        this.messages = newMessages != null ? newMessages : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChatMessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
        return new ChatMessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatMessageViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.bind(message, message.getSenderUserId() == currentUserId);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class ChatMessageViewHolder extends RecyclerView.ViewHolder {
        private final LinearLayout layoutMessageRoot;
        private final MaterialCardView cardMessage;
        private final TextView textSenderName;
        private final TextView textMessageBody;
        private final TextView textMessageTime;

        public ChatMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutMessageRoot = itemView.findViewById(R.id.layoutMessageRoot);
            cardMessage = itemView.findViewById(R.id.cardMessage);
            textSenderName = itemView.findViewById(R.id.textSenderName);
            textMessageBody = itemView.findViewById(R.id.textMessageBody);
            textMessageTime = itemView.findViewById(R.id.textMessageTime);
        }

        public void bind(ChatMessage message, boolean isMine) {
            Context context = itemView.getContext();

            layoutMessageRoot.setGravity(isMine ? Gravity.END : Gravity.START);

            int backgroundColor = ContextCompat.getColor(
                    context,
                    isMine ? R.color.primary_blue : R.color.light_background
            );
            int textColor = ContextCompat.getColor(
                    context,
                    isMine ? android.R.color.white : R.color.text_primary
            );
            int metaColor = ContextCompat.getColor(
                    context,
                    isMine ? android.R.color.white : R.color.text_secondary
            );

            cardMessage.setCardBackgroundColor(backgroundColor);
            textSenderName.setText(isMine ? "Ban" : message.getSenderName());
            textSenderName.setTextColor(metaColor);
            textMessageBody.setText(message.getMessage());
            textMessageBody.setTextColor(textColor);
            textMessageTime.setText(Utils.formatDateTime(message.getCreatedAt()));
            textMessageTime.setTextColor(metaColor);
        }
    }
}
