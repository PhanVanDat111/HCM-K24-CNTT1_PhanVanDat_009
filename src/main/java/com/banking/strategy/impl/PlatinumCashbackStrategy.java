package com.banking.strategy.impl;

import com.banking.models.constant.CardTier;
import com.banking.models.constant.SpendingCategory;
import com.banking.strategy.CashbackStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PlatinumCashbackStrategy implements CashbackStrategy {

    private static final BigDecimal GROCERY_RATE = new BigDecimal("0.03"); // 3%
    private static final BigDecimal TRAVEL_RATE = new BigDecimal("0.05");  // 5%

    @Override
    public BigDecimal calculateCashback(BigDecimal amount, SpendingCategory category) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal rate;
        switch (category) {
            case GROCERY:
                rate = GROCERY_RATE;
                break;
            case TRAVEL:
                rate = TRAVEL_RATE;
                break;
            case OTHER:
            default:
                rate = BigDecimal.ZERO;
                break;
        }

        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public CardTier getSupportedTier() {
        return CardTier.PLATINUM;
    }
}
