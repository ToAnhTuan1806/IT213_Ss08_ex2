package com.example.ex2.splitter;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bộ chia văn bản Markdown theo phân cấp tiêu đề (# H1, ## H2, ### H3).
 * Bảo toàn ngữ cảnh phân cấp qua nội dung và metadata.
 */
public class MarkdownHeaderSplitter extends TextSplitter {

    private static final Pattern HEADER_PATTERN = Pattern.compile("^(#{1,6})\\s+(.+)$", Pattern.MULTILINE);

    private final int minChunkSizeChars;
    private final boolean includeHeaderPathInContent;

    public MarkdownHeaderSplitter() {
        this(50, true);
    }

    public MarkdownHeaderSplitter(int minChunkSizeChars, boolean includeHeaderPathInContent) {
        this.minChunkSizeChars = minChunkSizeChars;
        this.includeHeaderPathInContent = includeHeaderPathInContent;
    }

    public int getMinChunkSizeChars() {
        return minChunkSizeChars;
    }

    public boolean isIncludeHeaderPathInContent() {
        return includeHeaderPathInContent;
    }

    @Override
    public List<Document> apply(List<Document> documents) {
        List<Document> result = new ArrayList<>();
        for (Document doc : documents) {
            result.addAll(splitDocumentWithMetadata(doc));
        }
        return result;
    }

    @Override
    protected List<String> splitText(String text) {
        List<Document> docs = splitDocumentWithMetadata(new Document(text));
        List<String> textChunks = new ArrayList<>();
        for (Document d : docs) {
            textChunks.add(d.getText());
        }
        return textChunks;
    }

    private List<Document> splitDocumentWithMetadata(Document originalDoc) {
        String text = originalDoc.getText();
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }

        List<HeaderSection> rawSections = parseSections(text);
        List<HeaderSection> mergedSections = mergeSmallSections(rawSections);

        List<Document> outputDocs = new ArrayList<>();
        for (HeaderSection section : mergedSections) {
            Map<String, Object> metadata = new HashMap<>(originalDoc.getMetadata());
            
            // Bổ sung metadata phân cấp tiêu đề
            if (!section.headerPath.isEmpty()) {
                metadata.put("header_path", String.join(" > ", section.headerPath));
                for (int i = 0; i < section.headerPath.size(); i++) {
                    metadata.put("header_level_" + (i + 1), section.headerPath.get(i));
                }
            }
            metadata.put("chunk_char_count", section.content.length());

            String finalContent = section.content;
            if (includeHeaderPathInContent && !section.headerPath.isEmpty()) {
                finalContent = "[Ngữ cảnh: " + String.join(" > ", section.headerPath) + "]\n" + section.content;
            }

            outputDocs.add(new Document(finalContent, metadata));
        }

        return outputDocs;
    }

    private List<HeaderSection> parseSections(String text) {
        List<HeaderSection> sections = new ArrayList<>();
        Matcher matcher = HEADER_PATTERN.matcher(text);

        List<HeaderMatch> matches = new ArrayList<>();
        while (matcher.find()) {
            matches.add(new HeaderMatch(
                    matcher.start(),
                    matcher.end(),
                    matcher.group(1).length(), // Cấp độ header (1: #, 2: ##, ...)
                    matcher.group(2).trim()    // Tiêu đề header
            ));
        }

        // Không có header: trả về toàn bộ văn bản
        if (matches.isEmpty()) {
            sections.add(new HeaderSection(Collections.emptyList(), text.trim()));
            return sections;
        }

        // Đoạn mở đầu trước header đầu tiên
        if (matches.get(0).start > 0) {
            String preamble = text.substring(0, matches.get(0).start).trim();
            if (!preamble.isEmpty()) {
                sections.add(new HeaderSection(Collections.emptyList(), preamble));
            }
        }

        Map<Integer, String> currentHeaders = new TreeMap<>();

        for (int i = 0; i < matches.size(); i++) {
            HeaderMatch current = matches.get(i);
            int contentStart = current.end;
            int contentEnd = (i + 1 < matches.size()) ? matches.get(i + 1).start : text.length();

            String sectionBody = text.substring(contentStart, contentEnd).trim();

            // Cập nhật cây phân cấp tiêu đề cha - con
            currentHeaders.entrySet().removeIf(entry -> entry.getKey() >= current.level);
            currentHeaders.put(current.level, current.title);

            List<String> headerPath = new ArrayList<>(currentHeaders.values());
            String fullSectionContent = "#".repeat(current.level) + " " + current.title + "\n" + sectionBody;

            sections.add(new HeaderSection(headerPath, fullSectionContent.trim()));
        }

        return sections;
    }

    private List<HeaderSection> mergeSmallSections(List<HeaderSection> sections) {
        List<HeaderSection> merged = new ArrayList<>();
        HeaderSection currentAccumulator = null;

        for (HeaderSection section : sections) {
            if (currentAccumulator == null) {
                currentAccumulator = section;
            } else {
                if (currentAccumulator.content.length() < minChunkSizeChars) {
                    // Gộp đoạn ngắn với đoạn tiếp theo để bảo toàn ngữ cảnh
                    String combinedContent = currentAccumulator.content + "\n\n" + section.content;
                    List<String> combinedPath = section.headerPath.isEmpty() ? currentAccumulator.headerPath : section.headerPath;
                    currentAccumulator = new HeaderSection(combinedPath, combinedContent);
                } else {
                    merged.add(currentAccumulator);
                    currentAccumulator = section;
                }
            }
        }

        if (currentAccumulator != null && !currentAccumulator.content.isEmpty()) {
            merged.add(currentAccumulator);
        }

        return merged;
    }

    private record HeaderMatch(int start, int end, int level, String title) {}
    private record HeaderSection(List<String> headerPath, String content) {}
}
