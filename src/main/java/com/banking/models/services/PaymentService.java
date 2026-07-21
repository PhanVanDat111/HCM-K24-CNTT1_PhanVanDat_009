package com.banking.models.services;

import com.banking.models.dto.PaymentRequest;
import com.banking.models.dto.PaymentResponse;

public interface PaymentService {

    /**
     * Thực hiện thanh toán quẹt thẻ tín dụng và tích điểm hoàn tiền.
     *
     * @param request Thông tin thanh toán (cardId, amount, category)
     * @return PaymentResponse Chứa kết quả giao dịch và số điểm hoàn tiền
     */
    PaymentResponse processPayment(PaymentRequest request);
}
