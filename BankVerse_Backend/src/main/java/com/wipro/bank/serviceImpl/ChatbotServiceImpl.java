package com.wipro.bank.serviceImpl;


import com.wipro.bank.ai.GeminiApiClient;
import com.wipro.bank.dto.*;
import com.wipro.bank.entity.*;
import com.wipro.bank.exception.ResourceNotFoundException;
import com.wipro.bank.repository.*;
import com.wipro.bank.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatbotServiceImpl implements ChatbotService {

    private final GeminiApiClient geminiApiClient;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    @Override
    public ChatResponse chat(String userEmail, String message) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Build banking context for AI
        String contextPrompt = buildBankingPrompt(user, message);
        String botReply = geminiApiClient.askGemini(contextPrompt);

        // Save chat history
        ChatMessage chatMessage = ChatMessage.builder()
                .user(user)
                .userMessage(message)
                .botResponse(botReply)
                .build();
        chatMessageRepository.save(chatMessage);

        return ChatResponse.builder()
                .message(botReply)
                .timestamp(chatMessage.getTimestamp())
                .build();
    }

    private String buildBankingPrompt(User user, String message) {

        Account account = accountRepository.findByUserId(user.getId())
                .orElse(null);

        String accountInfo = "";

        if (account != null) {

            accountInfo = "User account balance is "
                    + account.getBalance()
                    + " and account type is "
                    + account.getAccountType() + ". ";
        }

        return "You are FinGenie, an intelligent banking assistant for "
                + user.getFullName() + ". "
                + accountInfo
                + "Answer only banking-related questions about accounts, "
                + "transactions, loans, investments, and financial advice. "
                + "Be concise and helpful. "
                + "User question: " + message;
    }
}