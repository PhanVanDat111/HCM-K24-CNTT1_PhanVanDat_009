package com.banking.strategy;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.CardTier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class CashbackStrategyFactory {

    private final Map<CardTier, CashbackStrategy> strategyMap = new EnumMap<>(CardTier.class);

    public CashbackStrategyFactory(List<CashbackStrategy> strategies) {
        for (CashbackStrategy strategy : strategies) {
            strategyMap.put(strategy.getSupportedTier(), strategy);
        }
    }

    public CashbackStrategy getStrategy(CardTier tier) {
        CashbackStrategy strategy = strategyMap.get(tier);
        if (strategy == null) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    "Không tìm thấy chiến lược hoàn tiền cho hạng thẻ: " + tier);
        }
        return strategy;
    }
}
