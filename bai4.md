# Báo cáo tối ưu Prompt bóc tách dữ liệu khiếu nại khách hàng chống ảo tưởng

## Phần 1: Tiêu đề bài tập và tóm tắt yêu cầu

- **Tên bài tập**: BÀI 4: Tối ưu Prompt - Bóc tách dữ liệu khiếu nại khách hàng chống ảo tưởng (Mức độ Giỏi)
- **Mục tiêu**: Thiết kế và triển khai một prompt tối ưu giúp mô hình ngôn ngữ lớn (LLM) bóc tách dữ liệu có cấu trúc từ phản hồi tự do của khách hàng một cách chính xác mà không gặp phải hiện tượng ảo tưởng dữ liệu (hallucination). 
- **Đầu ra mong muốn**: Trích xuất dữ liệu khớp hoàn toàn với cấu trúc Java Record `ComplaintExtraction` bao gồm:
  - `orderCode` (mã đơn hàng)
  - `issueType` (phân loại sự cố chuẩn hóa dạng Enum)
  - `delayHours` (thời gian trễ được quy đổi chính xác ra đơn vị giờ)
  - `customerDemand` (yêu cầu cụ thể của khách hàng)
  - `requiresUrgentEscalation` (đánh giá mức độ khẩn cấp cần can thiệp dựa trên nghiệp vụ)

## Phần 2: Giả lập nội dung cuộc trò chuyện thực tế với AI

### Câu lệnh Prompt gửi cho AI

```text
Bạn là một trợ lý AI phân tích dữ liệu khiếu nại khách hàng cực kỳ chính xác, hoạt động như một API bóc tách dữ liệu chống ảo tưởng (anti-hallucination).
Hãy bóc tách dữ liệu từ văn bản khiếu nại của khách hàng và điền vào cấu trúc dữ liệu theo đúng yêu cầu.

QUY TẮC PHÂN TÍCH CHỐNG ẢO TƯỞNG VÀ TÍNH TOÁN:
1. TÌM MÃ ĐƠN HÀNG (orderCode):
   - Tìm kiếm mã đơn hàng có cấu trúc bắt đầu bằng dấu '#' hoặc các định dạng ký tự số đi kèm chữ.
   - Ví dụ: "#APP-9981" -> Trích xuất chính xác là "APP-9981".
2. PHÂN LOẠI SỰ CỐ (issueType):
   - Bắt buộc phải chuẩn hóa và quy về một trong các giá trị enum sau (không tự bịa giá trị khác):
     - LATE_DELIVERY (Giao hàng trễ, chậm trễ thời gian)
     - DAMAGED_GOODS (Hàng hóa bị hư hỏng, vỡ, móp méo)
     - WRONG_ITEM (Giao sai mẫu mã, sai sản phẩm)
     - REFUND_REQUEST (Yêu cầu hoàn tiền không do trễ hạn/hư hỏng)
     - OTHER (Các lỗi khác không thuộc nhóm trên)
3. TÍNH TOÁN THỜI GIAN TRỄ THỰC TẾ (delayHours):
   - Bạn phải chuyển đổi thời gian trễ được đề cập thành đơn vị GIỜ (integer).
   - Nếu khách hàng nói "Trễ hẹn tới tận 4 ngày", hãy thực hiện phép tính: 4 * 24 = 96. Ghi giá trị là 96.
   - Không để trống hoặc ghi chuỗi văn bản. Bắt buộc phải là một số nguyên (int).
4. YÊU CẦU CỦA KHÁCH HÀNG (customerDemand):
   - Bóc tách yêu cầu trực tiếp của khách hàng từ đoạn văn (ví dụ: yêu cầu kiểm tra hàng, yêu cầu hoàn tiền, yêu cầu đền bù).
5. ĐÁNH GIÁ ĐỘ KHẨN CẤP (requiresUrgentEscalation):
   - Trả về kiểu boolean (true hoặc false).
   - Đặt thành `true` nếu thuộc một trong các điều kiện sau: khách hàng trực tiếp yêu cầu hoàn tiền ("hoàn tiền"), thể hiện thái độ rất bực tức, đe dọa khiếu nại lên cấp cao hơn, hoặc thời gian trễ vượt quá 72 giờ.
   - Ngược lại đặt thành `false`.

Hãy trả về kết quả dưới định dạng JSON khớp hoàn hảo với Schema sau:
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "ComplaintExtraction",
  "type": "object",
  "properties": {
    "orderCode": { "type": "string" },
    "issueType": { "type": "string" },
    "delayHours": { "type": "integer" },
    "customerDemand": { "type": "string" },
    "requiresUrgentEscalation": { "type": "boolean" }
  },
  "required": ["orderCode", "issueType", "delayHours", "customerDemand", "requiresUrgentEscalation"]
}

VĂN BẢN KHIẾU NẠI KHÁCH HÀNG:
"""Đơn hàng công nghệ mã #APP-9981 giao chậm quá. Tôi đặt từ thứ Hai mà tới giờ là thứ Sáu rồi vẫn chưa thấy tăm hơi đâu. Lúc mua nhân viên cam kết giao trong vòng 24 giờ. Trễ hẹn tới tận 4 ngày rồi! Tôi yêu cầu kiểm tra ngay, nếu do lỗi vận chuyển thì hoàn tiền lại cho tôi."""
```

### Phản hồi của AI (Tóm tắt & Kết quả JSON thu được)

**Tóm tắt phản hồi:** AI đã đọc hiểu cấu trúc quy tắc nghiêm ngặt, thực hiện thành công việc quy đổi "4 ngày" thành `96` giờ, chuẩn hóa phân loại sự cố thành `LATE_DELIVERY`, nhận diện yêu cầu hoàn tiền là một tác nhân kích hoạt mức độ khẩn cấp cao (`requiresUrgentEscalation` = `true`), và trả về định dạng JSON chuẩn xác mà không cần bất kỳ từ dẫn hay ký tự rác nào xung quanh.

**JSON đầu ra thực tế thu được:**
```json
{
  "orderCode": "APP-9981",
  "issueType": "LATE_DELIVERY",
  "delayHours": 96,
  "customerDemand": "Kiểm tra đơn hàng và hoàn tiền lại nếu do lỗi vận chuyển",
  "requiresUrgentEscalation": true
}
```