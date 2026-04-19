package com.capstone.intelligencehub.controller;

import com.capstone.intelligencehub.service.PdfIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PdfIngestionService pdfIngestionService;

    /**
     * POST /api/admin/ingest-pdfs
     * Triggers re-ingestion of all PDFs from the configured classpath folder.
     * Useful during development or when new manuals are added.
     */
    @PostMapping("/ingest-pdfs")
    public ResponseEntity<String> ingestPdfs() {
        try {
            pdfIngestionService.ingestAllPdfs();
            return ResponseEntity.ok("PDF ingestion completed successfully.");
        } catch (Exception e) {
            log.error("PDF ingestion failed", e);
            return ResponseEntity.internalServerError()
                .body("PDF ingestion failed: " + e.getMessage());
        }
    }
}
