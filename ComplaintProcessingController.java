package com.example.crm.controller;

import com.example.crm.dto.ComplaintSummary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/crm/complaint")
public class ComplaintProcessingController {

    private final ChatClient chatClient;

    public ComplaintProcessingController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @PostMapping("/parse")
    public ComplaintSummary parseComplaintContent(@RequestBody String rawComplaintText) {
        // 1. Định nghĩa BeanOutputConverter cho Java Record ComplaintSummary
        BeanOutputConverter<ComplaintSummary> outputConverter = new BeanOutputConverter<>(ComplaintSummary.class);

        // 2. Lấy cấu trúc JSON Schema được tự động sinh ra bởi Converter
        String formatOptions = outputConverter.getFormat();

        // 3. Xây dựng System Grounding Prompt ép LLM trích xuất chính xác theo Schema
        String promptText = """
            [NHIỆM VỤ]
            Bạn là Chuyên gia Phân tích Dữ liệu Khiếu nại CRM.
            Hãy bóc tách thông tin từ văn bản phản ánh khiếu nại của khách hàng dưới đây thành cấu trúc dữ liệu JSON chính xác.

            [VĂN BẢN KHIẾU NẠI THÔ DE NẠP VÀO]
            ---
            {raw_text}
            ---

            [QUY TẮC BÓC TÁCH VÀ CHỐNG ẢO TƯỞNG]
            1. BẮT BUỘC tuân thủ định dạng JSON được yêu cầu dưới đây:
            {format}
            2. Chỉ bóc tách thông tin có căn cứ trực tiếp từ văn bản trên. Không tự ý suy đoán mã khách hàng hoặc mã ticket nếu văn bản không đề cập.
            3. Nếu không tìm thấy customerId, trả về 'UNKNOWN'. Nếu không có ticketId, trả về 'N/A'.
            """;

        PromptTemplate template = new PromptTemplate(promptText);
        Prompt prompt = template.create(Map.of(
                "raw_text", rawComplaintText,
                "format", formatOptions
        ));

        // 4. Gọi LLM và tự động parse response thành POJO ComplaintSummary
        String responseContent = this.chatClient.prompt(prompt)
                .call()
                .content();

        return outputConverter.convert(responseContent);
    }
}
