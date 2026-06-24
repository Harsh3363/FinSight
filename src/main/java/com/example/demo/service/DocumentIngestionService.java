package com.example.demo.service;

import dev.langchain4j.data.document.Metadata;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class DocumentIngestionService {
    private final PdfService pdfService;
    private final IngestionService ingestionService;

    public DocumentIngestionService(PdfService pdfService, IngestionService ingestionService) {
        this.pdfService = pdfService;
        this.ingestionService = ingestionService;
    }


    public String ingestPdf(byte[] pdfBytes) throws IOException {
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IllegalArgumentException("PDF body is empty.");
        }
        String text = pdfService.extractText(pdfBytes);
        List<String> chunks = pdfService.chunkText(text);
        for (String chunk : chunks) {
            Metadata documentMetaData = pdfService.getDocumentName(chunk);
            ingestionService.ingest(chunk,documentMetaData);

        }
        return "Uploaded successfully";
    }

}
