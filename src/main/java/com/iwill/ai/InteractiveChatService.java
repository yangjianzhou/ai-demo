package com.iwill.ai;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Service
public class InteractiveChatService {

    private final ChatClient chatClient;
    private final List<String> conversationHistory;
    private boolean sessionActive = true;

    private String welcomeMessage ="Welcome to my first AI";

    @Value("${app.interactive.prompt:You > }")
    private String prompt;

    @Autowired
    public InteractiveChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
        this.conversationHistory = new ArrayList<>();
    }

    public void startInteractiveSession() {
        Scanner scanner = new Scanner(System.in);

        System.out.println(welcomeMessage);
        System.out.println("=".repeat(50));

        while (sessionActive) {
            System.out.print(prompt);
            String userInput = scanner.nextLine().trim();

            if (isExitCommand(userInput)) {
                endSession();
                continue;
            }

            if (isHelpCommand(userInput)) {
                showHelp();
                continue;
            }

            if (isClearCommand(userInput)) {
                clearHistory();
                continue;
            }

            if (userInput.isEmpty()) {
                continue;
            }

            processUserInput(userInput);
        }

        scanner.close();
        System.out.println("👋 Thank you for chatting! Goodbye!");
    }

    private void processUserInput(String userInput) {
        try {
            conversationHistory.add("User: " + userInput);

            System.out.print("AI  : ");

            // Stream the response for real-time interaction
            chatClient.prompt()
                    .user(userInput)
                    .stream()
                    .content()
                    .toIterable().forEach(chunk -> {
                        System.out.print(chunk);
                        System.out.flush();
                    });

            System.out.println(); // New line after response

            // Add AI response to history
            String lastResponse = getLastAiResponse();
            conversationHistory.add("AI: " + lastResponse);

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            System.out.println("Please try again.");
        }
    }

    private String getLastAiResponse() {
        // For simplicity, we'll get a fresh response to store in history
        // In a real app, you'd capture the streamed response
        return chatClient.prompt()
                .user(conversationHistory.get(conversationHistory.size() - 1).replace("User: ", ""))
                .call()
                .content();
    }

    private boolean isExitCommand(String input) {
        return input.equalsIgnoreCase("quit") ||
                input.equalsIgnoreCase("exit") ||
                input.equalsIgnoreCase("bye");
    }

    private boolean isHelpCommand(String input) {
        return input.equalsIgnoreCase("help");
    }

    private boolean isClearCommand(String input) {
        return input.equalsIgnoreCase("clear") || input.equalsIgnoreCase("reset");
    }

    private void showHelp() {
        System.out.println("\n📖 Available Commands:");
        System.out.println("  • Type your message to chat with AI");
        System.out.println("  • 'help' - Show this help message");
        System.out.println("  • 'clear' - Clear conversation history");
        System.out.println("  • 'quit', 'exit', 'bye' - End the session");
        System.out.println("  • Press Enter without typing to skip");
        System.out.println();
    }

    private void clearHistory() {
        conversationHistory.clear();
        System.out.println("🗑️ Conversation history cleared!");
    }

    private void endSession() {
        sessionActive = false;
        System.out.println("\nEnding chat session...");
    }

    public List<String> getConversationHistory() {
        return new ArrayList<>(conversationHistory);
    }

    public int getConversationCount() {
        return conversationHistory.size() / 2; // Each conversation has user + AI response
    }
}
