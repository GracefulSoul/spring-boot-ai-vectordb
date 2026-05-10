package com.gracefulsoul.ai.repository;

import com.gracefulsoul.ai.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Document entity
 * Provides methods for CRUD operations and vector similarity search
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /**
     * Find documents by title containing the given text
     */
    List<Document> findByTitleContainingIgnoreCase(String title);

    /**
     * Find documents by source
     */
    List<Document> findBySource(String source);

    /**
     * Vector similarity search using pgvector
     * Finds documents with embeddings most similar to the given embedding
     * Uses cosine similarity operator (<=>)
     */
    @Query(value = "SELECT * FROM documents " +
           "WHERE embedding IS NOT NULL " +
           "ORDER BY embedding <=> CAST(:embedding AS vector) " +
           "LIMIT :limit", nativeQuery = true)
    List<Document> findSimilarDocuments(@Param("embedding") String embedding, @Param("limit") int limit);

    /**
     * Vector similarity search with minimum similarity threshold
     * Uses CAST for type conversion
     */
    @Query(value = "SELECT * FROM documents " +
           "WHERE embedding IS NOT NULL " +
           "AND (embedding <=> CAST(:embedding AS vector)) < :threshold " +
           "ORDER BY embedding <=> CAST(:embedding AS vector) " +
           "LIMIT :limit", nativeQuery = true)
    List<Document> findSimilarDocumentsWithThreshold(
            @Param("embedding") String embedding,
            @Param("threshold") float threshold,
            @Param("limit") int limit);
}
