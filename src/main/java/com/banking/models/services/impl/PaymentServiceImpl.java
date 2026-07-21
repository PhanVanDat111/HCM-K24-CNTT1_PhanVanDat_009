package com.banking.models.services.impl;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.CardStatus;
import com.banking.models.constant.SpendingCategory;
import com.banking.models.dto.PaymentRequest;
import com.banking.models.dto.PaymentResponse;
import com.banking.models.entities.CreditCard;
import com.banking.models.entities.Transaction;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.TransactionRepository;
import com.banking.models.services.PaymentService;
import com.banking.strategy.CashbackStrategy;
import com.banking.strategy.CashbackStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final CreditCardRepository creditCardRepository;
    private final TransactionRepository transactionRepository;
    private final CashbackStrategyFactory cashbackStrategyFactory;

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // 1. Kiểm tra & Parse category từ Front-end (ném HTTP 422 nếu không hợp lệ)
        SpendingCategory category = SpendingCategory.parseCategory(request.getCategory());

        // 2. Tìm thẻ tín dụng
        CreditCard card = creditCardRepository.findById(request.getCardId())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                        "Không tìm thấy thẻ tín dụng với ID: " + request.getCardId()));

        // 3. Kiểm tra trạng thái thẻ (Status = INACTIVE -> ném HTTP 422)
        if (card.getStatus() == CardStatus.INACTIVE) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    "Thẻ tín dụng đang bị khóa (INACTIVE), không thể thực hiện giao dịch hoàn tiền");
        }

        // 4. Lựa chọn Strategy và tính tiền hoàn lại (Cashback)
        CashbackStrategy strategy = cashbackStrategyFactory.getStrategy(card.getCardTier());
        BigDecimal cashbackAmount = strategy.calculateCashback(request.getAmount(), category);

        // 5. Cập nhật ví điểm thưởng của thẻ
        BigDecimal currentReward = card.getRewardPoints() != null ? card.getRewardPoints() : BigDecimal.ZERO;
        BigDecimal newRewardBalance = currentReward.add(cashbackAmount);
        card.setRewardPoints(newRewardBalance);
        creditCardRepository.save(card);

        // 6. Lưu lịch sử giao dịch
        Transaction transaction = Transaction.builder()
                .creditCard(card)
                .amount(request.getAmount())
                .category(category)
                .cashbackAmount(cashbackAmount)
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);

        // 7. Trả về kết quả giao dịch
        return PaymentResponse.builder()
                .transactionId(savedTransaction.getId())
                .cardId(card.getId())
                .amount(request.getAmount())
                .cashbackAmount(cashbackAmount)
                .category(category)
                .cardTier(card.getCardTier())
                .newRewardBalance(newRewardBalance)
                .build();
    }
}
