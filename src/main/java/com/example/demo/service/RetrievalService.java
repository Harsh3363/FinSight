package com.example.demo.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class RetrievalService {
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingService embeddingService;


    public RetrievalService(EmbeddingStore<TextSegment> embeddingStore, EmbeddingService embeddingService) {
        this.embeddingStore = embeddingStore;
        this.embeddingService = embeddingService;
    }



    public List<TextSegment> search(String question){
        Embedding embeddedQuestion = embeddingService.generateEmbedding(question);
        EmbeddingSearchRequest request =
                EmbeddingSearchRequest.builder()

                        .queryEmbedding(embeddedQuestion)

                        .maxResults(3)

                        .minScore(0.6)

                        .build();

        EmbeddingSearchResult<TextSegment> result =
                embeddingStore.search(request);

        return result.matches().stream().map(EmbeddingMatch::embedded).toList();
    }

}
