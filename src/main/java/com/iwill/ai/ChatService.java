package com.iwill.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient){
        this.chatClient = chatClient;
    }

    public String chat(String input){
       // return chatClient.prompt().user(input).call().content();
        return chatClient.prompt(input).call().content();
    }
}
