/*
Reference https://dev.to/rprabhu/aiml-langchain4j-chat-memory-3b31#:~:text=Managing%20ChatMessage%20s%20manually%20is,MessageWindowChatMemory%20%2C%20SystemMessage%20is%20not%20evicted.
 */
package com.hi.ms.gentest.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.StreamingResponseHandler;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import dev.langchain4j.model.output.Response;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

public class LLMService {
    private static Logger logger = Logger.getLogger(LLMService.class.getName());
    private static Duration timeout = Duration.ofSeconds(600); //has always been 240


    public static String beginChatWithChatMemory(String question, String llmModel, String baseUrl) {

        ChatMemory memory = MessageWindowChatMemory.withMaxMessages(3);

        StreamingChatLanguageModel model = getModel(llmModel, baseUrl);

        while (!"exit".equalsIgnoreCase(question)) {

            memory.add(UserMessage.from(question));
            CompletableFuture<Response<AiMessage>> futureResponse = new CompletableFuture<>();
            model.generate(memory.messages(), new StreamingResponseHandler<AiMessage>() {

                @Override
                public void onNext(String token) {
                    System.out.print(token);
                }

                @Override
                public void onComplete(Response<AiMessage> response) {
                    if(response != null) {
                        memory.add(response.content());
                        futureResponse.complete(response);
                    }
                }

                @Override
                public void onError(Throwable error) {
                    futureResponse.completeExceptionally(error);
                }
            });
            //return memory.toString();

            if(futureResponse != null) {
                try {
                    futureResponse.join();
                    AiMessage aiMessage = futureResponse.get().content();
                    String result = aiMessage.text();
                    return result;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } catch (ExecutionException e) {
                    throw new RuntimeException(e);
                } catch (CompletionException e) {
                    logger.warning(e.getMessage());
                    return null;
                }
//            return futureResponse.toString();
//            question = console.readLine("\n\nPlease enter your question - 'exit' to quit: ");
            }
            else return null;
        }
        return memory.toString();
    }

    private static final Map<String, StreamingChatLanguageModel> MODELS = new ConcurrentHashMap<>();

    private static StreamingChatLanguageModel getModel(String name, String baseUrl) {
        return MODELS.computeIfAbsent(name, n ->
                OllamaStreamingChatModel.builder()
                        .baseUrl(baseUrl)
                        .modelName(n)
                        .timeout(timeout)
                        .numCtx(256000) //NEW ADDITION   https://docs.ollama.com/faq
                        .temperature(0.0)
                        .build()
        );
    }
}
