package com.gracefulsoul.ai.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for RAG query
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagRequest {
    private String query;
    private Integer limit;
}
