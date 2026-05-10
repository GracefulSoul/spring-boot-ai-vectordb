package com.gracefulsoul.ai.controller;

import com.gracefulsoul.ai.entity.Document;
import com.gracefulsoul.ai.entity.DocumentRequest;
import com.gracefulsoul.ai.entity.RagRequest;
import com.gracefulsoul.ai.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for RAG operations
 * Provides endpoints for document management and RAG queries
 */
@Slf4j
@RestController
@RequestMapping("/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    /**
     * Add a new document to the vector database
     * POST /api/rag/documents
     */
    @PostMapping("/documents")
    public ResponseEntity<Document> addDocument(@RequestBody DocumentRequest request) {
        log.info("Adding new document: {}", request.getTitle());
        try {
            Document document = ragService.addDocument(
                    request.getTitle(),
                    request.getContent(),
                    request.getSource(),
                    request.getMetadata()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(document);
        } catch (Exception e) {
            log.error("Error adding document", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieve documents similar to a query
     * POST /api/rag/search
     */
    @PostMapping("/search")
    public ResponseEntity<List<Document>> searchDocuments(@RequestBody RagRequest request) {
        log.info("Searching documents for query: {}", request.getQuery());
        try {
            int limit = request.getLimit() != null ? request.getLimit() : 5;
            List<Document> documents = ragService.retrieveDocuments(request.getQuery(), limit);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error searching documents", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Generate answer using RAG (Retrieval Augmented Generation)
     * POST /api/rag/generate
     */
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateAnswer(@RequestBody RagRequest request) {
        log.info("Generating answer for query: {}", request.getQuery());
        try {
            String answer = ragService.generateAnswer(request.getQuery());
            
            // Also retrieve relevant documents for context
            List<Document> documents = ragService.retrieveDocuments(request.getQuery(), 3);
            
            return ResponseEntity.ok(Map.of(
                    "query", request.getQuery(),
                    "answer", answer,
                    "documents", documents
            ));
        } catch (Exception e) {
            log.error("Error generating answer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get all documents
     * GET /api/rag/documents
     */
    @GetMapping("/documents")
    public ResponseEntity<List<Document>> getAllDocuments() {
        log.info("Fetching all documents");
        try {
            List<Document> documents = ragService.getAllDocuments();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error fetching documents", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete a document
     * DELETE /api/rag/documents/{id}
     */
    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        log.info("Deleting document with id: {}", id);
        try {
            ragService.deleteDocument(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting document", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Health check endpoint
     * GET /api/rag/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
