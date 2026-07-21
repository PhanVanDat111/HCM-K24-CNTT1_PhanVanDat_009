package com.banking.strategy;

import com.banking.models.constant.CardTier;
import com.banking.models.constant.SpendingCategory;

import java.math.BigDecimal;

public interface CashbackStrategy {
    
    /**
     * Tính toán số tiền hoàn tiền (Cashback) dựa vào số tiền thanh toán và danh mục chi tiêu.
     */
    BigDecimal calculateCashback(BigDecimal amount, SpendingCategory category);

    /**
     * Trả về hạng thẻ được hỗ trợ bởi strategy này.
     */
    CardTier getSupportedTier();
}
