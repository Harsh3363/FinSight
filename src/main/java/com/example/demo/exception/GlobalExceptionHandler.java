package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.net.ConnectException;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        String received = ex.getContentType() != null ? ex.getContentType().toString() : "(none)";
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(Map.of(
                "error", "Unsupported Media Type",
                "receivedContentType", received,
                "message", """
                        Postman did not send the file. Common causes:
                        1) Yellow warning on file: Settings -> General -> Working directory -> set to your PDF folder, then re-select the file.
                        2) FinSight collection has a global Content-Type: application/json header — remove it for this request.
                        3) Or use POST /documents/upload/binary with Body -> binary -> select PDF instead."""
        ));
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Map<String, String>> handleMultipart(MultipartException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Bad Request",
                "message", """
                        No file was sent. If Postman shows a yellow warning on the file path, set your
                        Working directory in Settings -> General to the folder with your PDF, then re-select it.
                        Alternative: POST /documents/upload/binary with Body -> binary -> select PDF."""
        ));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Map<String, String>> handleMissingPart(MissingServletRequestPartException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Bad Request",
                "message", "Missing required multipart part \"file\". Re-select the PDF in Postman (a warning icon means the file path is invalid)."
        ));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of(
                "error", "Payload Too Large",
                "message", "PDF exceeds the 25MB upload limit."
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Bad Request",
                "message", ex.getMessage()
        ));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        if (isOllamaConnectionFailure(ex)) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "error", "Ollama unavailable",
                    "message", """
                            Could not connect to Ollama at http://localhost:11434.
                            Start it with: ollama serve
                            Then pull models: ollama pull gemma3:4b && ollama pull nomic-embed-text"""
            ));
        }
        throw ex;
    }

    private boolean isOllamaConnectionFailure(Throwable ex) {
        while (ex != null) {
            if (ex instanceof ConnectException) {
                return true;
            }
            ex = ex.getCause();
        }
        return false;
    }
}
