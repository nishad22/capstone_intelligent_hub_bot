package com.capstone.intelligencehub.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Explicit PGVector store configuration.
 *
 * In Spring AI 1.0.0-M6 the class moved to:
 *   org.springframework.ai.vectorstore.pgvector.PgVectorStore
 *
 * Comment this class out if you prefer pure auto-configuration via
 * application.yml spring.ai.vectorstore.pgvector.* properties.
 */
//@Configuration
//public class VectorStoreConfig {
//
//    @Bean
//    public PgVectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
//        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
//            .dimensions(1536)
//            .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
//            .indexType(PgVectorStore.PgIndexType.HNSW)
//            .initializeSchema(true)
//            .build();
//    }
//}
