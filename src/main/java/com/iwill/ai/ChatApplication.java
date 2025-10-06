package com.iwill.ai;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ChatApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);

    }

    @Bean
    public CommandLineRunner run(InteractiveChatService chatService) {
        return args -> {
            chatService.startInteractiveSession();
        };
    }
}
