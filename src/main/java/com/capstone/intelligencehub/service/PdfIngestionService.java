package com.capstone.intelligencehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfIngestionService {

    private final VectorStore vectorStore;

    @Value("${app.rag.chunk-size:800}")
    private int chunkSize;

    @Value("${app.rag.chunk-overlap:100}")
    private int chunkOverlap;

    @Value("${app.pdf.ingestion-path:classpath:manuals/}")
    private String ingestionPath;

    /**
     * Scans the ingestion path for all *.pdf files, splits them into chunks,
     * embeds each chunk via the configured embedding model, and persists them
     * into PGVector.
     *
     * Call this once at startup (via DataInitializer) or expose as an admin endpoint.
     */
    public void ingestAllPdfs() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources(ingestionPath + "*.pdf");

        if (resources.length == 0) {
            log.warn("No PDF files found at path: {}", ingestionPath);
            return;
        }

        log.info("Found {} PDF(s) to ingest", resources.length);

        for (Resource resource : resources) {
            ingestSinglePdf(resource);
        }
    }

    public void ingestSinglePdf(Resource resource) {
        log.info("Ingesting PDF: {}", resource.getFilename());

        // Step 1: Load PDF pages as Documents
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
        List<Document> rawDocuments = pdfReader.get();

        // Step 2: Split into smaller chunks
        TokenTextSplitter splitter  = TokenTextSplitter.builder()
                .withChunkSize(1000)
                .withMinChunkSizeChars(5)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = splitter.apply(rawDocuments);

        log.info("PDF '{}' split into {} chunks", resource.getFilename(), chunks.size());

        // Step 3: Embed and store in PGVector
        // VectorStore.add() calls the embedding model automatically and persists
        vectorStore.add(chunks);

        log.info("Successfully stored {} chunks from '{}' in PGVector", chunks.size(), resource.getFilename());
    }
}
