package com.example.ex2.config;

import com.example.ex2.splitter.MarkdownHeaderSplitter;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Cấu hình các Bean TextSplitter cho hệ thống CRM:
 * - tokenTextSplitter: Cấu hình cho Loại A (Quy trình tuần tự).
 * - markdownHeaderSplitter: Cấu hình cho Loại B (Quy chế phân cấp Markdown).
 */
@Configuration
public class ChunkingConfig {

    /**
     * Bean 1: TokenTextSplitter - Tối ưu cho quy trình tuần tự (Loại A).
     * - defaultChunkSize (300 tokens): Đủ chứa 1-2 bước kèm điều kiện.
     * - minChunkSizeChars (100 ký tự): Tránh tạo chunk rác/tiêu đề ngắn, bảo vệ ngữ cảnh.
     * - keepSeparator (true): Giữ ngắt dòng và liên kết giữa các bước.
     */
    @Bean(name = "tokenTextSplitter")
    @Primary
    public TextSplitter tokenTextSplitter() {
        return new TokenTextSplitter(300, 100, 10, 10000, true);
    }

    /**
     * Bean 2: MarkdownHeaderSplitter - Tối ưu cho quy chế phân cấp (Loại B).
     * - minChunkSizeChars (80 ký tự): Tránh tách tiêu đề rỗng thành chunk riêng.
     * - includeHeaderPathInContent (true): Đính kèm breadcrumb phân cấp vào nội dung chunk.
     */
    @Bean(name = "markdownHeaderSplitter")
    public TextSplitter markdownHeaderSplitter() {
        return new MarkdownHeaderSplitter(80, true);
    }
}
