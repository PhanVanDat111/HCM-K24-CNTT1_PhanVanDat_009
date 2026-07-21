# Prompt History - Nhật ký trao đổi với AI

Tài liệu ghi lại toàn bộ các câu lệnh (Prompts) và quy trình điều hướng AI agent để hoàn thành bài tập hệ thống **Core Banking - Tích điểm hoàn tiền (Cashback/Rewards)**.

---

## 1. Prompt Khởi động & Đọc hiểu Đề bài
> **User Prompt**: "hãy giải bài tập theo các yêu cầu mà đề đã cho" (Kèm theo 5 ảnh chụp yêu cầu bài tập).
>
> **Mục tiêu**: AI đọc và phân tích toàn bộ yêu cầu trong các bức ảnh bao gồm:
> - Phần I: Dự án Base Code Spring Boot CoreBanking.
> - Phần II: Yêu cầu nghiệp vụ hệ thống tích điểm hoàn tiền thẻ tín dụng (STANDARD, PLATINUM; GROCERY 1%/3%, TRAVEL 0.5%/5%, Khác 0%).
> - Phần III: Nhiệm vụ sinh viên (1. Phân tích & SRS.md; 2. Code Java Entities, Strategy Pattern, API Payment; 3. Exception Handling HTTP 422 cho thẻ INACTIVE & Invalid Category).
> - Phần IV: Quy định nộp bài (`SRS.md`, `Prompt_History.md`).

---

## 2. Prompt Phân tích & Thiết kế Kiến trúc (SRS.md)
> **AI Action**: Tự động rà soát base code hiện tại, phân tích mô hình lớp và thiết kế tài liệu `SRS.md`.
>
> **Nội dung thiết kế**:
> - Thiết kế các Entity: `CreditCard`, `Transaction`, `Customer`.
> - Xây dựng Bảng quyết định (Decision Table) kết hợp giữa CardTier, Category, CardStatus và Tỷ lệ % Cashback.
> - Thiết kế ứng dụng **Strategy Pattern** cho việc tính toán % Cashback để đảm bảo tính mở mở rộng (OCP) và Clean Code.

---

## 3. Prompt Lập trình Tính năng Core & Strategy Pattern
> **AI Action**: Thực hiện tạo các file nguồn Java cho dự án:
> - Enum `CardTier` (`STANDARD`, `PLATINUM`), `CardStatus` (`ACTIVE`, `INACTIVE`), `SpendingCategory` (`GROCERY`, `TRAVEL`, `OTHER`).
> - JPA Entities: `CreditCard.java`, `Transaction.java`.
> - Repositories: `CreditCardRepository.java`, `TransactionRepository.java`.
> - Strategy Pattern: `CashbackStrategy`, `StandardCashbackStrategy`, `PlatinumCashbackStrategy`, `CashbackStrategyFactory`.
> - DTOs: `PaymentRequest`, `PaymentResponse`.
> - Service: `PaymentService`, `PaymentServiceImpl`.
> - Controller: `PaymentController`.

---

## 4. Prompt Xử lý Ngoại lệ HTTP 422 (Unprocessable Entity)
> **AI Action**:
> - Xây dựng logic trong `SpendingCategory.parseCategory()` và `PaymentServiceImpl`:
>   - Kiểm tra `category` không hợp lệ -> throw `BusinessException(422, "Danh mục chi tiêu không hợp lệ...")`.
>   - Kiểm tra `card.getStatus() == CardStatus.INACTIVE` -> throw `BusinessException(422, "Thẻ tín dụng đang bị khóa...")`.
> - Cấu hình tích hợp thành công với `GlobalExceptionHandler` của hệ thống base code để phản hồi đúng chuẩn HTTP 422.

---

## 5. Prompt Kiểm thử & Hoàn thiện Nộp bài
> **AI Action**:
> - Tạo `PaymentServiceTest.java` với Unit Tests phủ toàn bộ các case trong Decision Table và các kịch bản lỗi HTTP 422.
> - Đảm bảo tạo đủ các file tài liệu bắt buộc `SRS.md` và `Prompt_History.md` ở thư mục gốc của repository.
