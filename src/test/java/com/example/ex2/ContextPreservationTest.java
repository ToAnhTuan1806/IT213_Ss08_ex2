package com.example.ex2;

import com.example.ex2.splitter.MarkdownHeaderSplitter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ContextPreservationTest {

    @Test
    @DisplayName("Bảo vệ ngữ cảnh Loại A: TokenTextSplitter không cắt nhỏ các bước ngắn nhờ minChunkSizeChars và keepSeparator")
    void testTypeAWorkflowContextPreservation() {
        TokenTextSplitter splitter = new TokenTextSplitter(300, 100, 10, 10000, true);

        String workflowText = """
                QUY TRÌNH HOÀN TIỀN
                Bước 1: Tiếp nhận yêu cầu hoàn tiền từ cổng CSKH trực tuyến và ghi nhận mã đơn hàng trong SLA 24h.
                Bước 2: Kiểm tra đối chiếu điều kiện hoàn tiền trong vòng 07 ngày, xác thực lỗi từ phía nhà cung cấp.
                Bước 3: Phê duyệt tài chính và ký duyệt lệnh chuyển khoản từ Kế toán trưởng.
                """;

        Document doc = new Document(workflowText, Map.of("source", "refund_policy.txt"));
        List<Document> chunks = splitter.apply(List.of(doc));

        assertThat(chunks).isNotEmpty();
        // Kiểm tra độ dài tối thiểu, không bị cắt vụn tiêu đề
        for (Document chunk : chunks) {
            assertThat(chunk.getText().length()).isGreaterThanOrEqualTo(100);
            assertThat(chunk.getMetadata()).containsKey("source");
        }
    }

    @Test
    @DisplayName("Bảo vệ ngữ cảnh Loại B: MarkdownHeaderSplitter gộp đề mục quá ngắn vào điều khoản con và đính kèm breadcrumb")
    void testTypeBMarkdownContextPreservation() {
        MarkdownHeaderSplitter splitter = new MarkdownHeaderSplitter(80, true);

        String markdownText = """
                # CHƯƠNG I: QUY ĐỊNH CHUNG
                ## Điều 1: Mục đích
                Quy chế này quy định về chính sách chăm sóc và quyền lợi của hội viên thân thiết trên toàn hệ thống CRM.
                ## Điều 2: Định nghĩa
                Điểm thưởng là điểm số tích lũy từ các hóa đơn thanh toán hợp lệ theo tỷ lệ quy đổi quy định.
                """;

        Document doc = new Document(markdownText, Map.of("category", "loyalty"));
        List<Document> chunks = splitter.apply(List.of(doc));

        assertThat(chunks).isNotEmpty();
        for (Document chunk : chunks) {
            // Kiểm tra breadcrumb ngữ cảnh phân cấp
            assertThat(chunk.getText()).contains("[Ngữ cảnh:");
            // Kiểm tra metadata phân cấp tiêu đề
            assertThat(chunk.getMetadata()).containsKey("header_path");
            assertThat(chunk.getMetadata().get("header_path").toString()).contains("CHƯƠNG I");
        }
    }
}
