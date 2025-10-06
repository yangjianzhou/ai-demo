package com.iwill.ai;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AdvancedInteractiveService {

    private final ChatClient chatClient;
    private final Scanner scanner;
    private boolean advancedMode = false;

    @Autowired
    public AdvancedInteractiveService(ChatClient chatClient) {
        this.chatClient = chatClient;
        this.scanner = new Scanner(System.in);
    }

    public void startAdvancedSession() {
        System.out.println("🎯 Advanced Interactive AI Chat Started!");
        System.out.println("Choose mode: [1] Basic Chat [2] Advanced Mode");
        System.out.print("Select (1/2): ");

        String modeChoice = scanner.nextLine();
        advancedMode = "2".equals(modeChoice);

        if (advancedMode) {
            startAdvancedMode();
        } else {
            startBasicMode();
        }
    }

    private void startBasicMode() {
        System.out.println("\n💬 Basic Chat Mode Activated!");
        System.out.println("Type your messages below...\n");

        while (true) {
            System.out.print("You: ");
            String input = scanner.nextLine();

            if (isExitCommand(input)) break;

            String response = chatClient.prompt()
                    .user(input)
                    .call()
                    .content();

            System.out.println("AI: " + response);
            System.out.println();
        }
    }

    private void startAdvancedMode() {
        System.out.println("\n🚀 Advanced Mode Activated!");
        showAdvancedHelp();

        while (true) {
            System.out.print("\nCommand > ");
            String input = scanner.nextLine();

            if (isExitCommand(input)) break;

            switch (input.toLowerCase()) {
                case "help":
                    showAdvancedHelp();
                    break;
                case "translate":
                    handleTranslation();
                    break;
                case "code":
                    handleCodeGeneration();
                    break;
                case "analyze":
                    handleSentimentAnalysis();
                    break;
                case "story":
                    handleStoryGeneration();
                    break;
                case "quiz":
                    handleQuizMode();
                    break;
                default:
                    handleCustomPrompt(input);
                    break;
            }
        }
    }

    private void handleTranslation() {
        System.out.print("Enter text to translate: ");
        String text = scanner.nextLine();
        System.out.print("Target language: ");
        String language = scanner.nextLine();

        String prompt = String.format("""
            Translate the following text to %s. 
            Provide only the translation without any additional text.
            
            Text: %s
            """, language, text);

        String translation = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        System.out.println("🌐 Translation: " + translation);
    }

    private void handleCodeGeneration() {
        System.out.print("Enter programming language: ");
        String language = scanner.nextLine();
        System.out.print("Describe what you want to code: ");
        String description = scanner.nextLine();

        String prompt = String.format("""
            Write %s code for: %s
            Provide only the code with minimal explanation.
            Make sure the code is complete and runnable.
            """, language, description);

        String code = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        System.out.println("💻 Generated Code:\n" + code);
    }

    private void handleSentimentAnalysis() {
        System.out.print("Enter text to analyze: ");
        String text = scanner.nextLine();

        String prompt = """
            Analyze the sentiment of this text and provide:
            1. Sentiment (Positive/Negative/Neutral)
            2. Confidence level
            3. Key emotions detected
            4. Brief explanation
            
            Text: {text}
            """;

        PromptTemplate promptTemplate = new PromptTemplate(prompt);
        String analysis = chatClient.prompt()
                .user(u -> u.text(promptTemplate.render(Map.of("text", text))))
                .call()
                .content();

        System.out.println("📊 Sentiment Analysis:\n" + analysis);
    }

    private void handleStoryGeneration() {
        System.out.print("Enter story genre: ");
        String genre = scanner.nextLine();
        System.out.print("Enter main character: ");
        String character = scanner.nextLine();

        String story = chatClient.prompt()
                .user(u -> u.text("""
                    Write a short story in the %s genre with %s as the main character.
                    Make it engaging and 2-3 paragraphs long.
                    """.formatted(genre, character)))
                .call()
                .content();

        System.out.println("📖 Generated Story:\n" + story);
    }

    private void handleQuizMode() {
        System.out.print("Enter quiz topic: ");
        String topic = scanner.nextLine();

        String quiz = chatClient.prompt()
                .user(u -> u.text("""
                    Create a 3-question quiz about %s.
                    Format each question with multiple choice options (A, B, C, D).
                    Provide the correct answers at the end.
                    """.formatted(topic)))
                .call()
                .content();

        System.out.println(" Quiz:\n" + quiz);
    }

    private void handleCustomPrompt(String input) {
        System.out.println("AI: " + chatClient.prompt()
                .user(input)
                .call()
                .content());
    }

    private void showAdvancedHelp() {
        System.out.println("\n🎮 Advanced Mode Commands:");
        System.out.println("  • 'translate' - Translate text");
        System.out.println("  • 'code' - Generate code");
        System.out.println("  • 'analyze' - Analyze sentiment");
        System.out.println("  • 'story' - Generate a story");
        System.out.println("  • 'quiz' - Create a quiz");
        System.out.println("  • 'help' - Show this help");
        System.out.println("  • Type any other text for regular chat");
        System.out.println("  • 'quit' - Exit the application");
    }

    private boolean isExitCommand(String input) {
        return input.equalsIgnoreCase("quit") ||
                input.equalsIgnoreCase("exit");
    }
}
