package com.example.ex2.runner;

import com.example.ex2.service.DocumentChunkingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runner chạy thử nghiệm thực tế 2 TextSplitter trong Spring Context.
 */
@Slf4j
@Component
public class ChunkingDemonstrationRunner implements CommandLineRunner {

    private final DocumentChunkingService chunkingService;

    public ChunkingDemonstrationRunner(DocumentChunkingService chunkingService) {
        this.chunkingService = chunkingService;
    }

    @Override
    public void run(String... args) {
        log.info("================================================================================");
        log.info("🚀 KHỞI ĐỘNG HỆ THỐNG KIỂM THỬ CHIẾN LƯỢC CHUNKING CRM - SPRING AI");
        log.info("================================================================================");

        // 1. Kiểm tra đăng ký Bean trong Context
        log.info("[Spring Context Check] Đăng ký thành công Bean TokenTextSplitter: {}",
                chunkingService.getTokenTextSplitter().getClass().getSimpleName());
        log.info("[Spring Context Check] Đăng ký thành công Bean MarkdownHeaderSplitter: {}",
                chunkingService.getMarkdownHeaderSplitter().getClass().getSimpleName());

        // 2. Chạy thử nghiệm tài liệu Loại A (Token-based)
        demoTypeAWorkflowChunking();

        // 3. Chạy thử nghiệm tài liệu Loại B (Header-based)
        demoTypeBRegulationChunking();

        log.info("================================================================================");
        log.info("✅ HOÀN TẤT THỬ NGHIỆM CHIẾN LƯỢC CHUNKING CRM THÀNH CÔNG KHÔNG GẶP LỖI!");
        log.info("================================================================================");
    }

    private void demoTypeAWorkflowChunking() {
        log.info("\n--------------------------------------------------------------------------------");
        log.info("📄 THỬ NGHIỆM TÀI LIỆU LOẠI A: QUY TRÌNH HOÀN TIỀN (TOKEN-BASED CHUNKING)");
        log.info("--------------------------------------------------------------------------------");

        String docTypeA = """
                QUY TRÌNH HOÀN TIỀN VÀ XỬ LÝ KHIẾU NẠI KHÁCH HÀNG CRM
                
                Bước 1: Tiếp nhận yêu cầu hoàn tiền
                Nhân viên CSKH tiếp nhận yêu cầu từ cổng Portal, Hotline hoặc LiveChat. Thu thập đầy đủ mã đơn hàng, biên lai thanh toán và lý do yêu cầu hoàn tiền từ phía khách hàng. Ghi nhận thời gian tạo phiếu khiếu nại SLA 24h.
                
                Bước 2: Kiểm tra đối chiếu điều kiện hoàn tiền
                Hệ thống CRM tự động kiểm tra thời hạn khiếu nại (trong vòng 07 ngày kể từ ngày nhận hàng). Đối chiếu trạng thái đơn hàng trên kho và hệ thống giao vận: hàng bị lỗi do nhà sản xuất hoặc giao sai mẫu mã. Nếu thỏa mãn điều kiện, chuyển tiếp sang Bước 3. Nếu không thỏa mãn, gửi thông báo từ chối kèm lý do chi tiết.
                
                Bước 3: Thẩm định và phê duyệt tài chính
                Trưởng bộ phận CSKH phối hợp cùng Kế toán kiểm tra số tiền cần hoàn lại (bao gồm giá trị hàng hóa và phí vận chuyển nếu có). Kế toán trưởng ký duyệt điện tử trên hệ thống CRM trong vòng 04 giờ làm việc.
                
                Bước 4: Thực hiện giao dịch hoàn tiền qua cổng thanh toán
                Hệ thống CRM kết nối API cổng thanh toán (VNPay, ZaloPay, Thẻ tín dụng/ATM) để khởi tạo giao dịch hoàn tiền tự động về đúng tài khoản nguồn khách hàng đã thanh toán ban đầu. Lưu lại mã giao dịch tham chiếu Transaction ID.
                
                Bước 5: Gửi thông báo xác nhận hoàn tất cho khách hàng
                Hệ thống tự động kích hoạt gửi tin nhắn SMS Brandname và Email thông báo mã tra cứu giao dịch hoàn tiền cho khách hàng. Đóng ticket hỗ trợ trên hệ thống CRM và gửi khảo sát mức độ hài lòng (CSAT).
                """;

        Map<String, Object> metadataA = new HashMap<>();
        metadataA.put("doc_id", "DOC-CRM-TYPE-A-001");
        metadataA.put("doc_type", "WORKFLOW_PROCEDURE");
        metadataA.put("category", "REFUND_PROCESS");

        List<Document> chunksA = chunkingService.chunkWorkflowDocument(docTypeA, metadataA);

        log.info("📊 Kết quả phân tách Tài liệu Loại A:");
        log.info("   - Tổng số chunks tạo ra: {}", chunksA.size());
        for (int i = 0; i < chunksA.size(); i++) {
            Document chunk = chunksA.get(i);
            log.info("   ▶ [Chunk #{}] (Kích thước: {} ký tự) | Metadata: {}",
                    i + 1, chunk.getText().length(), chunk.getMetadata());
            log.info("     Nội dung chunk:\n{}", indentText(chunk.getText(), "       "));
        }
    }

    private void demoTypeBRegulationChunking() {
        log.info("\n--------------------------------------------------------------------------------");
        log.info("📄 THỬ NGHIỆM TÀI LIỆU LOẠI B: QUY CHẾ KHÁCH HÀNG THÂN THIẾT (HEADER-BASED CHUNKING)");
        log.info("--------------------------------------------------------------------------------");

        String docTypeB = """
                # CHƯƠNG I: QUY ĐỊNH CHUNG VỀ CHƯƠNG TRÌNH HỘI VIÊN
                
                ## Điều 1: Mục đích và phạm vi áp dụng
                Quy chế này quy định về chính sách chăm sóc, tích lũy điểm thưởng và các chế độ đãi ngộ dành riêng cho khách hàng cá nhân đăng ký tài khoản thành viên trên toàn hệ sinh thái CRM.
                
                ## Điều 2: Định nghĩa và giải thích từ ngữ
                - Điểm tích lũy (Reward Points): Điểm số được cộng vào ví thành viên sau mỗi giao dịch thành công.
                - Năm xét hạng: Chu kỳ 12 tháng liên tục tính từ ngày nâng hạng thẻ gần nhất.
                
                # CHƯƠNG II: TIÊU CHUẨN XẾP HẠNG THÀNH VIÊN
                
                ## Điều 3: Các hạng thẻ thành viên
                Hệ thống CRM phân chia 04 hạng hội viên chính:
                1. Hạng Bạc (Silver): Điểm chi tiêu từ 0 đến 9.999.000 VNĐ trong năm xét hạng.
                2. Hạng Vàng (Gold): Điểm chi tiêu từ 10.000.000 đến 29.999.000 VNĐ.
                3. Hạng Bạch Kim (Platinum): Điểm chi tiêu từ 30.000.000 đến 49.999.000 VNĐ.
                4. Hạng Kim Cương (Diamond): Điểm chi tiêu từ 50.000.000 VNĐ trở lên.
                
                ## Điều 4: Điều kiện duy trì và hạ hạng thẻ
                Kết thúc mỗi năm xét hạng, hệ thống sẽ tự động đối chiếu tổng chi tiêu thực tế để quyết định duy trì hạng thẻ hoặc hạ bậc hạng thẻ theo đúng khung quy định.
                
                # CHƯƠNG III: QUYỀN LỢI VÀ ĐẶC QUYỀN ƯU ĐÃI
                
                ## Điều 5: Cơ chế tích lũy điểm và quy đổi quà tặng
                - Hạng Bạc: Tích lũy 1% giá trị đơn hàng.
                - Hạng Vàng: Tích lũy 2% giá trị đơn hàng, tặng voucher sinh nhật 200.000 VNĐ.
                - Hạng Bạch Kim & Kim Cương: Tích lũy 5% giá trị đơn hàng, ưu tiên phục vụ tại quầy VIP và tặng quà sinh nhật cao cấp.
                """;

        Map<String, Object> metadataB = new HashMap<>();
        metadataB.put("doc_id", "DOC-CRM-TYPE-B-002");
        metadataB.put("doc_type", "LOYALTY_REGULATION");
        metadataB.put("category", "CUSTOMER_LOYALTY");

        List<Document> chunksB = chunkingService.chunkRegulationDocument(docTypeB, metadataB);

        log.info("📊 Kết quả phân tách Tài liệu Loại B:");
        log.info("   - Tổng số chunks tạo ra: {}", chunksB.size());
        for (int i = 0; i < chunksB.size(); i++) {
            Document chunk = chunksB.get(i);
            log.info("   ▶ [Chunk #{}] (Kích thước: {} ký tự) | Metadata: {}",
                    i + 1, chunk.getText().length(), chunk.getMetadata());
            log.info("     Nội dung chunk:\n{}", indentText(chunk.getText(), "       "));
        }
    }

    private String indentText(String text, String prefix) {
        return prefix + text.replace("\n", "\n" + prefix);
    }
}
