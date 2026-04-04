package com.example.travelling.adapters;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.models.AiChatMessage;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class AiChatAdapter extends RecyclerView.Adapter<AiChatAdapter.ChatViewHolder> {

    private final Context context;
    private final List<AiChatMessage> messages;

    public AiChatAdapter(Context context, List<AiChatMessage> messages) {
        this.context = context;
        this.messages = messages;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ai_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        AiChatMessage message = messages.get(position);
        boolean isUser = "user".equalsIgnoreCase(message.getRole());

        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) holder.cardMessage.getLayoutParams();
        params.gravity = isUser ? Gravity.END : Gravity.START;
        holder.cardMessage.setLayoutParams(params);

        if (isUser) {
            holder.cardMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.primary));
            holder.textRole.setText("Ban");
            holder.textRole.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            holder.textMessage.setTextColor(ContextCompat.getColor(context, android.R.color.white));
        } else {
            holder.cardMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface_subtle));
            holder.textRole.setText("AI");
            holder.textRole.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.textMessage.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        }
        holder.textMessage.setText(message.getContent());
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public void append(AiChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void clearAll() {
        int oldSize = messages.size();
        messages.clear();
        notifyItemRangeRemoved(0, oldSize);
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardMessage;
        final TextView textRole;
        final TextView textMessage;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            cardMessage = itemView.findViewById(R.id.cardMessage);
            textRole = itemView.findViewById(R.id.textRole);
            textMessage = itemView.findViewById(R.id.textMessage);
        }
    }
}
