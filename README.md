# BÀI TẬP 4: TỐI ƯU PROMPT - BÓC TÁCH DỮ LIỆU KHIẾU NẠI KHÁCH HÀNG CHỐNG ẢO TƯỞNG

## 1. THIẾT KẾ STRUCTURED OUTPUT & GROUNDING PROMPT

```text
[NHIỆM VỤ]
Bạn là Chuyên gia Phân tích Dữ liệu Khiếu nại CRM.
Hãy bóc tách thông tin từ văn bản phản ánh khiếu nại của khách hàng dưới đây thành cấu trúc dữ liệu JSON chính xác.

[VĂN BẢN KHIẾU NẠI THÔ DỰA VÀO]
---
{raw_text}
---

[QUY TẮC BÓC TÁCH VÀ CHỐNG ẢO TƯỞNG]
1. BẮT BUỘC tuân thủ định dạng JSON được yêu cầu dưới đây:
{format}
2. Chỉ bóc tách thông tin có căn cứ trực tiếp từ văn bản trên. Không tự ý suy đoán mã khách hàng hoặc mã ticket nếu văn bản không đề cập.
3. Nếu không tìm thấy customerId, trả về 'UNKNOWN'. Nếu không có ticketId, trả về 'N/A'.
```

---

## 2. MÃ NGUỒN CÁC FILE TRIỂN KHAI

- `ComplaintSummary.java`: Java Record chứa `@JsonPropertyDescription` cho các trường: `customerId`, `ticketId`, `complaintCategory`, `severity`, `summary`, `suggestedAction`.
- `ComplaintProcessingController.java`: Controller xử lý bóc tách dữ liệu tự động với `BeanOutputConverter<ComplaintSummary>`.

---

## 3. ƯU ĐIỂM CỦA CƠ CHẾ STRUCTURED OUTPUT RAG TRONG HỆ THỐNG CRM

1. **Chuẩn hóa dữ liệu cho hệ thống tự động (Downstream System Automation):** Kết quả trả về dạng JSON POJO giúp backend trực tiếp tạo Ticket trên Jira/Zendesk hoặc tự động gửi notification cảnh báo mức độ `CRITICAL` đến quản lý mà không cần viết regex phức tạp.
2. **Loại bỏ hoàn toàn lỗi Parse JSON:** Nhờ `BeanOutputConverter` tự động sinh JSON Schema injection vào prompt của Spring AI, LLM bị ép tuân thủ định dạng 100%, khắc phục tình trạng AI sinh thêm markdown ```json ... ``` làm crash backend.
3. **Kiểm soát Hallucination đối với trường thông tin bị thiếu:** Quy định rõ các fallback value (`UNKNOWN`, `N/A`) ngăn chặn LLM tự bịa ra mã khách hàng không có thực.
