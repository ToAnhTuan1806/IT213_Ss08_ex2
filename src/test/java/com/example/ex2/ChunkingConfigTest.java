package com.example.ex2;

import com.example.ex2.splitter.MarkdownHeaderSplitter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ChunkingConfigTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    @Qualifier("tokenTextSplitter")
    private TextSplitter tokenTextSplitter;

    @Autowired
    @Qualifier("markdownHeaderSplitter")
    private TextSplitter markdownHeaderSplitter;

    @Test
    @DisplayName("Kiểm tra việc đăng ký và khởi tạo 2 Bean TextSplitter trong Spring Context")
    void testTextSplitterBeansExist() {
        assertThat(applicationContext.containsBean("tokenTextSplitter")).isTrue();
        assertThat(applicationContext.containsBean("markdownHeaderSplitter")).isTrue();

        assertThat(tokenTextSplitter).isNotNull();
        assertThat(tokenTextSplitter).isInstanceOf(TokenTextSplitter.class);

        assertThat(markdownHeaderSplitter).isNotNull();
        assertThat(markdownHeaderSplitter).isInstanceOf(MarkdownHeaderSplitter.class);
    }
}
