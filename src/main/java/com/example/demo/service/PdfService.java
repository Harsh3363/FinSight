package com.example.demo.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


@Service
public class PdfService {

    public String extractText(MultipartFile file) throws IOException {
        return extractText(file.getBytes());
    }

    public String extractText(byte[] pdfBytes) throws IOException {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
    public Metadata getDocumentName(String chunk) throws IOException {
        Metadata documentMetaData = Document.document(chunk).metadata();
        return documentMetaData;
    }

    public List<String> chunkText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("No text could be extracted from the PDF. Upload a text-based PDF, not a scanned image.");
        }

        Document document = Document.from(text);

        DocumentSplitter splitter =
                DocumentSplitters.recursive(500, 50);

        List<TextSegment> segments =
                splitter.split(document);
        return segments.stream()
                .map(TextSegment::text)
                .toList();
    }
}
