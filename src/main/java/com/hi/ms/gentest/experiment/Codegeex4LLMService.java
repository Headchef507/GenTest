/*
Reference https://dev.to/rprabhu/aiml-langchain4j-chat-memory-3b31#:~:text=Managing%20ChatMessage%20s%20manually%20is,MessageWindowChatMemory%20%2C%20SystemMessage%20is%20not%20evicted.
 */
package com.hi.ms.gentest.experiment;

import com.hi.ms.gentest.service.LLMService;

import java.time.Duration;

public class Codegeex4LLMService extends LLMService {
    private static final String MODEL = "codegeex4";
    private static final String BASE_URL = "http://localhost:11434";
    private static Duration timeout = Duration.ofSeconds(120);


    public static String beginChatWithChatMemoryCodeGeex4(String question, String model, String baseUrl) {
        return beginChatWithChatMemory(question, model, baseUrl);
    }

}
