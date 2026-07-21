# Software Requirements Specification (SRS)
## Hệ thống Tích điểm Hoàn tiền (Cashback / Rewards) Thẻ Tín Dụng

---

## 1. Tổng quan hệ thống (System Overview)
Ngân hàng triển khai hệ thống **Tích điểm hoàn tiền (Cashback/Rewards)** cho Thẻ tín dụng nhằm kích cầu mua sắm. Mỗi khi khách hàng thực hiện giao dịch thanh toán quẹt thẻ (API Payment), hệ thống sẽ tự động tính toán số tiền/điểm hoàn lại (Cashback) dựa trên **Hạng thẻ (Card Tier)** và **Danh mục chi tiêu (Category)**, sau đó cập nhật trực tiếp vào ví điểm thưởng của thẻ tín dụng.

---

## 2. Thiết kế Cơ sở dữ liệu & Entity Model

### 2.1. Enum Types
- **CardTier**:
  - `STANDARD`: Hạng thẻ Chuẩn.
  - `PLATINUM`: Hạng thẻ Bạch kim.
- **CardStatus**:
  - `ACTIVE`: Thẻ đang hoạt động.
  - `INACTIVE`: Thẻ đang bị khóa / tạm dừng.
- **SpendingCategory**:
  - `GROCERY`: Siêu thị.
  - `TRAVEL`: Du lịch.
  - `OTHER`: Các danh mục khác (mua sắm thông thường, giải trí, ăn uống...).

### 2.2. Entity: CreditCard (`credit_cards`)
| Tên thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | Long | Primary Key, Auto Increment | Định danh thẻ tín dụng |
| `cardNumber` | String | Unique, Not Null, Length(20) | Số thẻ tín dụng |
| `cardTier` | CardTier (Enum) | EnumType.STRING, Not Null | Hạng thẻ (`STANDARD`, `PLATINUM`) |
| `status` | CardStatus (Enum) | EnumType.STRING, Not Null | Trạng thái thẻ (`ACTIVE`, `INACTIVE`) |
| `rewardPoints` | BigDecimal | Precision 19, Scale 4, Not Null | Số điểm/tiền hoàn tích lũy |
| `customer` | Customer | ManyToOne, Foreign Key | Khách hàng sở hữu thẻ |

### 2.3. Entity: Transaction (`transactions`)
| Tên thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | Long | Primary Key, Auto Increment | Định danh giao dịch |
| `creditCard` | CreditCard | ManyToOne, Foreign Key, Not Null | Thẻ tín dụng thực hiện giao dịch |
| `amount` | BigDecimal | Precision 19, Scale 4, Not Null | Số tiền giao dịch |
| `category` | SpendingCategory (Enum) | EnumType.STRING, Not Null | Danh mục chi tiêu |
| `cashbackAmount` | BigDecimal | Precision 19, Scale 4, Not Null | Số tiền/điểm hoàn lại trong giao dịch |
| `createdAt` | LocalDateTime | Not Null | Thời gian thực hiện giao dịch |

---

## 3. Bảng Quyết Định (Decision Table) cho Logic Tính % Cashback

Bảng quyết định kết hợp giữa **Hạng Thẻ (Card Tier)**, **Danh Mục Chi Tiêu (Category)**, và **Trạng Thái Thẻ (Card Status)**:

| Rule ID | Hạng Thẻ (Card Tier) | Danh Mục Chi Tiêu (Category) | Trạng Thái Thẻ (Status) | Tỷ lệ Hoàn tiền (%) | Kết quả Giao dịch & Xử lý |
|---|---|---|---|---|---|
| **R1** | `STANDARD` | `GROCERY` (Siêu thị) | `ACTIVE` | **1.0%** | Thành công. `Cashback = Amount * 1%`. |
| **R2** | `STANDARD` | `TRAVEL` (Du lịch) | `ACTIVE` | **0.5%** | Thành công. `Cashback = Amount * 0.5%`. |
| **R3** | `STANDARD` | `OTHER` (Khác) | `ACTIVE` | **0.0%** | Thành công. `Cashback = 0`. |
| **R4** | `PLATINUM` | `GROCERY` (Siêu thị) | `ACTIVE` | **3.0%** | Thành công. `Cashback = Amount * 3%`. |
| **R5** | `PLATINUM` | `TRAVEL` (Du lịch) | `ACTIVE` | **5.0%** | Thành công. `Cashback = Amount * 5%`. |
| **R6** | `PLATINUM` | `OTHER` (Khác) | `ACTIVE` | **0.0%** | Thành công. `Cashback = 0`. |
| **R7** | Any (`STANDARD`/`PLATINUM`) | Any | `INACTIVE` (Khóa) | N/A | **Thất bại (HTTP 422)**. Báo lỗi thẻ bị khóa. |
| **R8** | Any (`STANDARD`/`PLATINUM`) | Không hợp lệ (Invalid) | Any | N/A | **Thất bại (HTTP 422)**. Báo lỗi Category không hợp lệ. |

---

## 4. Kiến Trúc & Design Pattern (Strategy Pattern)

Hệ thống áp dụng **Strategy Pattern** để tính toán tỷ lệ Cashback nhằm đảm bảo nguyên tắc Clean Code và OCP (Open-Closed Principle):
- Interface `CashbackStrategy`: Khai báo phương thức `calculateCashback(BigDecimal amount, SpendingCategory category)` và `getSupportedTier()`.
- `StandardCashbackStrategy`: Triển khai logic tính toán cho hạng thẻ STANDARD.
- `PlatinumCashbackStrategy`: Triển khai logic tính toán cho hạng thẻ PLATINUM.
- `CashbackStrategyFactory`: Lựa chọn Strategy phù hợp theo `CardTier` của thẻ tín dụng.

---

## 5. Đặc tả API Payment

### Endpoint
- **URL**: `POST /api/v1/payments`
- **Content-Type**: `application/json`

### Request Body (`PaymentRequest`)
```json
{
  "cardId": 1,
  "amount": 1000000.0,
  "category": "GROCERY"
}
```

### Response Body Thành công (`200 OK`)
```json
{
  "code": 200,
  "message": "Payment processed successfully",
  "data": {
    "transactionId": 101,
    "cardId": 1,
    "amount": 1000000.0,
    "cashbackAmount": 10000.0,
    "category": "GROCERY",
    "cardTier": "STANDARD",
    "newRewardBalance": 10000.0
  }
}
```

### Response Body Lỗi Ngoại Lệ (`422 Unprocessable Entity`)
- Khi Thẻ bị khóa (`status == INACTIVE`):
```json
{
  "code": 422,
  "message": "Thẻ tín dụng đang bị khóa (INACTIVE), không thể thực hiện giao dịch",
  "data": null
}
```
- Khi Category không hợp lệ (ví dụ `"GAMING"`):
```json
{
  "code": 422,
  "message": "Danh mục chi tiêu không hợp lệ: GAMING",
  "data": null
}
```

---

## 6. Quy trình Xử lý Ngoại lệ (Exception Handling)
- Khi gặp điều kiện không thỏa mãn quy định nghiệp vụ (Thẻ `INACTIVE`, `category` sai format / không tồn tại, số tiền `amount <= 0`), `PaymentService` quăng `BusinessException(422, message)`.
- `GlobalExceptionHandler` sẽ bắt `BusinessException` và tự động trả về HTTP Response Header Code **422 Unprocessable Entity** kèm thông điệp chi tiết.
