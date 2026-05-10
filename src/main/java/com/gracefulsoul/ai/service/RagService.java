package com.gracefulsoul.ai.service;

import com.gracefulsoul.ai.entity.Document;
import com.gracefulsoul.ai.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG (Retrieval Augmented Generation) Service
 * Provides functionality for semantic search and generating responses based on retrieved documents
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final DocumentRepository documentRepository;
    private final EmbeddingService embeddingService;
    private final ChatModel chatModel;

    private static final int DEFAULT_RETRIEVAL_LIMIT = 5;

    /**
     * Add a document to the vector database
     * @param title document title
     * @param content document content
     * @param source source of the document
     * @param metadata additional metadata
     * @return saved document
     */
    public Document addDocument(String title, String content, String source, String metadata) {
        log.info("Adding document: {}", title);
        
        // Generate embedding for the document content
        float[] embedding = embeddingService.generateEmbedding(content);
        
        // Create and save document
        Document document = Document.builder()
                .title(title)
                .content(content)
                .source(source)
                .embedding(embedding)
                .metadata(metadata)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return documentRepository.save(document);
    }

    /**
     * Retrieve documents similar to the given query
     * @param query the search query
     * @param limit maximum number of documents to retrieve
     * @return list of similar documents
     */
    public List<Document> retrieveDocuments(String query, int limit) {
        log.debug("Retrieving documents for query: {}", query);
        
        // Generate embedding for the query
        float[] queryEmbedding = embeddingService.generateEmbedding(query);
        
        // Search for similar documents
        return documentRepository.findSimilarDocuments(
                convertEmbeddingToString(queryEmbedding),
                limit
        );
    }

    /**
     * Retrieve documents with similarity threshold
     * @param query the search query
     * @param threshold similarity threshold (lower is more similar)
     * @param limit maximum number of documents to retrieve
     * @return list of similar documents meeting the threshold
     */
    public List<Document> retrieveDocumentsWithThreshold(String query, float threshold, int limit) {
        log.debug("Retrieving documents with threshold for query: {}", query);
        
        float[] queryEmbedding = embeddingService.generateEmbedding(query);
        
        return documentRepository.findSimilarDocumentsWithThreshold(
                convertEmbeddingToString(queryEmbedding),
                threshold,
                limit
        );
    }

    /**
     * Generate answer using RAG
     * Retrieves relevant documents and uses them to generate a contextual answer
     * @param query user query
     * @return generated answer
     */
    public String generateAnswer(String query) {
        log.info("Generating answer for query: {}", query);
        
        // Retrieve relevant documents
        List<Document> documents = retrieveDocuments(query, DEFAULT_RETRIEVAL_LIMIT);
        
        if (documents.isEmpty()) {
            log.warn("No relevant documents found for query: {}", query);
            return "죄송합니다. 관련 정보를 찾을 수 없습니다.";
        }
        
        // Build context from retrieved documents
        String context = buildContext(documents);
        
        // Create prompt with context
        String systemPrompt = "당신은 도움이 되는 AI 어시스턴트입니다. " +
                "다음 제공된 문서를 기반으로 사용자의 질문에 답변해주세요. " +
                "문서에 없는 정보는 모르겠다고 말해주세요.\n\n" +
                "=== 참고 문서 ===\n" +
                context;
        
        SystemMessage systemMessage = new SystemMessage(systemPrompt);
        UserMessage userMessage = new UserMessage(query);
        
        // Generate answer using Ollama
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        
        return chatModel.call(prompt).getResult().getOutput().getContent();
    }

    /**
     * Build context string from retrieved documents
     * @param documents list of retrieved documents
     * @return formatted context string
     */
    private String buildContext(List<Document> documents) {
        return documents.stream()
                .map(doc -> String.format("[문서] %s\n내용: %s\n출처: %s\n",
                        doc.getTitle(),
                        doc.getContent(),
                        doc.getSource() != null ? doc.getSource() : "미지정"))
                .collect(Collectors.joining("\n---\n"));
    }

    /**
     * Convert embedding float array to string format for pgvector
     * @param embedding float array embedding
     * @return string representation of embedding
     */
    private String convertEmbeddingToString(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * List all documents in the database
     * @return list of all documents
     */
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    /**
     * Delete a document
     * @param id document ID
     */
    public void deleteDocument(Long id) {
        log.info("Deleting document with id: {}", id);
        documentRepository.deleteById(id);
    }
}
