package com.example.crm.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record ComplaintSummary(
    @JsonPropertyDescription("Mã định danh khách hàng nếu có trong văn bản, nếu không tìm thấy phải trả về chuỗi 'UNKNOWN'")
    String customerId,

    @JsonPropertyDescription("Mã sự cố/Ticket ID nếu có trong văn bản, nếu không có trả về chuỗi 'N/A'")
    String ticketId,

    @JsonPropertyDescription("Phân loại khiếu nại: SERVICE_QUALITY (Chất lượng dịch vụ), BILLING (Thanh toán/Hóa đơn), DELAY (Chậm trễ), OTHER (Khác)")
    String complaintCategory,

    @JsonPropertyDescription("Mức độ nghiêm trọng của khiếu nại: LOW, MEDIUM, HIGH, CRITICAL")
    String severity,

    @JsonPropertyDescription("Tóm tắt ngắn gọn nội dung cốt lõi của khiếu nại (tối đa 3 câu)")
    String summary,

    @JsonPropertyDescription("Hành động đề xuất để nhân viên CRM giải quyết cho khách hàng")
    String suggestedAction
) {}
