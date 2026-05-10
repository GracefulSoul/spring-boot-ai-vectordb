package com.gracefulsoul.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

/**
 * Service for generating embeddings using Ollama
 * Converts text into vector representations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    /**
     * Generate embedding for a given text
     * @param text the text to embed
     * @return float array representing the embedding vector
     */
    public float[] generateEmbedding(String text) {
        log.debug("Generating embedding for text of length: {}", text.length());
        return embeddingModel.embed(text);
    }

    /**
     * Generate embeddings for multiple texts
     * @param texts list of texts to embed
     * @return array of embedding vectors
     */
    public float[][] generateEmbeddings(java.util.List<String> texts) {
        return embeddingModel.embed(texts).toArray(float[][]::new);
    }
}
