package com.example.ai.complaint;

import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.parser.BeanOutputParser;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ComplaintService {

    private final ChatClient chatClient;

    public ComplaintService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ComplaintExtraction parseComplaint(String rawText) {
        BeanOutputParser<ComplaintExtraction> parser = new BeanOutputParser<>(ComplaintExtraction.class);
        String format = parser.getFormat();

        String systemInstructions = """
            Bạn là một trợ lý AI phân tích dữ liệu khiếu nại khách hàng cực kỳ chính xác, hoạt động như một API bóc tách dữ liệu chống ảo tưởng (anti-hallucination).
            Hãy bóc tách dữ liệu từ văn bản khiếu nại của khách hàng và điền vào cấu trúc dữ liệu theo đúng yêu cầu.
            
            QUY TẮC PHÂN TÍCH CHỐNG ẢO TƯỞNG VÀ TÍNH TOÁN:
            1. TÌM MÃ ĐƠN HÀNG (orderCode):
               - Tìm kiếm mã đơn hàng có cấu trúc bắt đầu bằng dấu '#' hoặc các định dạng ký tự số đi kèm chữ. 
               - Ví dụ: \"#APP-9981\" -> Trích xuất chính xác là \"APP-9981\".
            2. PHÂN LOẠI SỰ CỐ (issueType):
               - Bắt buộc phải chuẩn hóa và quy về một trong các giá trị enum sau (không tự bịa giá trị khác):
                 - LATE_DELIVERY (Giao hàng trễ, chậm trễ thời gian)
                 - DAMAGED_GOODS (Hàng hóa bị hư hỏng, vỡ, móp méo)
                 - WRONG_ITEM (Giao sai mẫu mã, sai sản phẩm)
                 - REFUND_REQUEST (Yêu cầu hoàn tiền không do trễ hạn/hư hỏng)
                 - OTHER (Các lỗi khác không thuộc nhóm trên)
            3. TÍNH TOÁN THỜI GIAN TRỄ THỰC TẾ (delayHours):
               - Bạn phải chuyển đổi thời gian trễ được đề cập thành đơn vị GIỜ (integer).
               - Nếu khách hàng nói \"Trễ hẹn tới tận 4 ngày\", hãy thực hiện phép tính: 4 * 24 = 96. Ghi giá trị là 96.
               - Không để trống hoặc ghi chuỗi văn bản. Bắt buộc phải là một số nguyên (int).
            4. YÊU CẦU CỦA KHÁCH HÀNG (customerDemand):
               - Bóc tách yêu cầu trực tiếp của khách hàng từ đoạn văn (ví dụ: yêu cầu kiểm tra hàng, yêu cầu hoàn tiền, yêu cầu đền bù).
            5. ĐÁNH GIÁ ĐỘ KHẨN CẤP (requiresUrgentEscalation):
               - Trả về kiểu boolean (true hoặc false).
               - Đặt thành `true` nếu thuộc một trong các điều kiện sau: khách hàng trực tiếp yêu cầu hoàn tiền (\"hoàn tiền\"), thể hiện thái độ rất bực tức, đe dọa khiếu nại lên cấp cao hơn, hoặc thời gian trễ vượt quá 72 giờ.
               - Ngược lại đặt thành `false`.
            
            {format}
            
            VĂN BẢN KHIẾU NẠI KHÁCH HÀNG:
            \"\"{userInput}\"\"
            """;

        PromptTemplate template = new PromptTemplate(systemInstructions);
        Prompt prompt = template.create(Map.of("userInput", rawText, "format", format));

        String response = chatClient.call(prompt).getResult().getOutput().getContent();
        return parser.parse(response);
    }
}