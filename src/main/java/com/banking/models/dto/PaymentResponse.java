package com.banking.models.dto;

import com.banking.models.constant.CardTier;
import com.banking.models.constant.SpendingCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long transactionId;
    private Long cardId;
    private BigDecimal amount;          // Tổng tiền đã trừ
    private BigDecimal cashbackAmount;  // Số điểm/tiền hoàn nhận được trong giao dịch đó
    private SpendingCategory category;
    private CardTier cardTier;
    private BigDecimal newRewardBalance; // Ví điểm thưởng tích lũy sau khi hoàn
}
