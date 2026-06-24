package com.example.demo.service;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {
    private final ChatModel chatModel;
    private final RetrievalService retrievalService;

    public ChatService(ChatModel chatModel, RetrievalService retrievalService) {
        this.chatModel = chatModel;
        this.retrievalService = retrievalService;
    }

    public String chat(String question) {
        List<TextSegment> matches = retrievalService.search(question);
        String context = matches.stream().map(TextSegment::text).collect(Collectors.joining("\n"));
        String prompt = """
                You are a helpful document assistant.
                Answer the user's question using ONLY the provided context.
                If the answer cannot be found in the context, respond with:
                "I could not find that information in the uploaded document."
                 not make up information.
                Context:
                %s
                Question:
                %s
                """.formatted(context, question);
        return chatModel.chat(prompt);
    }
}
