package com.capstone.intelligencehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductManualService {

    private final VectorStore vectorStore;

    @Value("${app.rag.top-k:4}")
    private int topK;

    /**
     * Called by the AI Tool "searchProductManual".
     * Converts the user's query to an embedding, finds the top-K most relevant
     * chunks from PGVector, and returns them as a single concatenated context string.
     *
     * @param query the natural-language query from the user
     * @return relevant manual excerpts joined into one block of text
     */
    public String searchProductManual(String query) {
        log.info("Tool invoked → searchProductManual(\"{}\")", query);

        List<Document> results = vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(topK).build()
        );

        if (results.isEmpty()) {
            return "No relevant information found in the product manuals for: " + query;
        }

        String context = results.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        log.info("Retrieved {} chunks from PGVector for query: '{}'", results.size(), query);
        return context;
    }
}
