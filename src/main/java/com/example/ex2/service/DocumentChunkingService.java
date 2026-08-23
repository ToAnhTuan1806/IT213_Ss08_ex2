package com.example.ex2.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service xử lý phân tách tài liệu CRM theo các chiến lược.
 */
@Service
public class DocumentChunkingService {

    private final TextSplitter tokenTextSplitter;
    private final TextSplitter markdownHeaderSplitter;

    public DocumentChunkingService(
            @Qualifier("tokenTextSplitter") TextSplitter tokenTextSplitter,
            @Qualifier("markdownHeaderSplitter") TextSplitter markdownHeaderSplitter) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.markdownHeaderSplitter = markdownHeaderSplitter;
    }

    /**
     * Phân tách tài liệu Loại A (Quy trình hoàn tiền) bằng TokenTextSplitter.
     */
    public List<Document> chunkWorkflowDocument(String content, Map<String, Object> metadata) {
        Document document = new Document(content, metadata);
        return tokenTextSplitter.apply(List.of(document));
    }

    /**
     * Phân tách tài liệu Loại B (Quy chế hội viên) bằng MarkdownHeaderSplitter.
     */
    public List<Document> chunkRegulationDocument(String content, Map<String, Object> metadata) {
        Document document = new Document(content, metadata);
        return markdownHeaderSplitter.apply(List.of(document));
    }

    public TextSplitter getTokenTextSplitter() {
        return tokenTextSplitter;
    }

    public TextSplitter getMarkdownHeaderSplitter() {
        return markdownHeaderSplitter;
    }
}
