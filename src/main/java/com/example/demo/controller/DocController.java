package com.example.demo.controller;

import com.example.demo.service.DocumentIngestionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/documents")
public class DocController {
    private final DocumentIngestionService documentIngestionService;


    public DocController(DocumentIngestionService documentIngestionService) {
        this.documentIngestionService = documentIngestionService;
    }

//    @PostMapping("/upload")
//    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
//        if (file == null || file.isEmpty()) {
//            throw new IllegalArgumentException(
//                    "No file received. In Postman, if you see a yellow warning on the file, " +
//                    "go to Settings -> General -> Working directory and set it to the folder containing your PDF, " +
//                    "then re-select the file."
//            );
//        }
//        return documentIngestionService.ingestPdf(pdfService.extractText(file));
//    }

    @PostMapping(value = "/upload/binary", consumes = {MediaType.APPLICATION_PDF_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public String uploadBinary(@RequestBody byte[] pdfBytes) throws IOException {

        return documentIngestionService.ingestPdf(pdfBytes);
    }


}
