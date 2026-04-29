package com.example.ecganomalies.ui.main.chatbot;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.ecganomalies.databinding.FragmentChatbotBinding;
import com.example.ecganomalies.model.ChatMessage;
import java.util.ArrayList;
import java.util.List;
import android.widget.Toast;

public class ChatBotFragment extends Fragment {

    private FragmentChatbotBinding binding;
    private ChatBotViewModel viewModel;
    private ChatAdapter adapter;
    private List<ChatMessage> messageList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChatbotBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ChatBotViewModel.class);

        setupRecyclerView();
        observeViewModel();
        setupListeners();
    }

    private void setupRecyclerView() {
        adapter = new ChatAdapter(requireContext(), messageList);
        binding.rvChat.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChat.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnSend.setOnClickListener(v -> sendMessage());

        binding.etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        binding.btnClearChat.setOnClickListener(v -> viewModel.clearChat());
    }

    private void sendMessage() {
        String msg = binding.etMessage.getText().toString().trim();
        if (msg.isEmpty()) return;
        binding.etMessage.setText("");
        viewModel.sendMessage(msg);
    }

    private void observeViewModel() {
        viewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            if (messages != null) {
                messageList.clear();
                messageList.addAll(messages);
                adapter.notifyDataSetChanged();
                binding.rvChat.scrollToPosition(adapter.getItemCount() - 1);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.btnSend.setEnabled(isLoading == null || !isLoading);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}