package com.example.ecganomalies.ui.main.chatbot;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ecganomalies.R;
import com.example.ecganomalies.model.ChatMessage;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER = 0;
    private static final int TYPE_BOT = 1;
    private static final int TYPE_TYPING = 2;

    private Context context;
    private List<ChatMessage> messages;

    public ChatAdapter(Context context, List<ChatMessage> messages) {
        this.context = context;
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage msg = messages.get(position);
        if (msg.isTyping()) return TYPE_TYPING;
        return msg.isUser() ? TYPE_USER : TYPE_BOT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view;
        switch (viewType) {
            case TYPE_USER:
                view = inflater.inflate(R.layout.item_chat_user, parent, false);
                return new UserViewHolder(view);
            case TYPE_BOT:
                view = inflater.inflate(R.layout.item_chat_bot, parent, false);
                return new BotViewHolder(view);
            case TYPE_TYPING:
                view = inflater.inflate(R.layout.item_chat_typing, parent, false);
                return new TypingViewHolder(view);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).bind(msg);
        } else if (holder instanceof BotViewHolder) {
            ((BotViewHolder) holder).bind(msg);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // Helper animation method – now static
    private static void animateAppearance(View view) {
        Animation anim = new AlphaAnimation(0.0f, 1.0f);
        anim.setDuration(300);
        view.startAnimation(anim);
    }

    // ----------- ViewHolders (static) -----------
    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.tvUserMessage);
        }
        void bind(ChatMessage msg) {
            textView.setText(msg.getContent());
            animateAppearance(itemView);
        }
    }

    static class BotViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        ImageView ivBot;
        BotViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.tvBotMessage);
            ivBot = itemView.findViewById(R.id.ivBotIcon);
        }
        void bind(ChatMessage msg) {
            textView.setText(msg.getContent());
            animateAppearance(itemView);
        }
    }

    static class TypingViewHolder extends RecyclerView.ViewHolder {
        TypingViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}