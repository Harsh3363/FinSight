package com.example.demo.service;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.stereotype.Service;

@Service
public class IngestionService {
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingService embeddingService;

    public IngestionService(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingService embeddingService
    ) {
        this.embeddingStore = embeddingStore;
        this.embeddingService = embeddingService;
    }

    public void ingest(String text, Metadata documentMetaData){
        Embedding embeddedText = embeddingService.generateEmbedding(text);
        System.out.println(documentMetaData + "inside ingestion service");
        TextSegment textSegment = TextSegment.from(text);
        embeddingStore.add(embeddedText,textSegment);

    }

}
