package com.banking;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.CardStatus;
import com.banking.models.constant.CardTier;
import com.banking.models.constant.SpendingCategory;
import com.banking.models.dto.PaymentRequest;
import com.banking.models.dto.PaymentResponse;
import com.banking.models.entities.Customer;
import com.banking.models.entities.CreditCard;
import com.banking.models.entities.Transaction;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.TransactionRepository;
import com.banking.models.services.impl.PaymentServiceImpl;
import com.banking.strategy.CashbackStrategyFactory;
import com.banking.strategy.impl.PlatinumCashbackStrategy;
import com.banking.strategy.impl.StandardCashbackStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private CreditCardRepository creditCardRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Spy
    private CashbackStrategyFactory cashbackStrategyFactory = new CashbackStrategyFactory(
            List.of(new StandardCashbackStrategy(), new PlatinumCashbackStrategy())
    );

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private CreditCard standardCard;
    private CreditCard platinumCard;
    private CreditCard inactiveCard;

    @BeforeEach
    void setUp() {
        Customer customer = Customer.builder().id(1L).fullName("Nguyen Van A").build();

        standardCard = CreditCard.builder()
                .id(1L)
                .cardNumber("4111111111111111")
                .cardTier(CardTier.STANDARD)
                .status(CardStatus.ACTIVE)
                .rewardPoints(BigDecimal.ZERO)
                .customer(customer)
                .build();

        platinumCard = CreditCard.builder()
                .id(2L)
                .cardNumber("4222222222222222")
                .cardTier(CardTier.PLATINUM)
                .status(CardStatus.ACTIVE)
                .rewardPoints(BigDecimal.ZERO)
                .customer(customer)
                .build();

        inactiveCard = CreditCard.builder()
                .id(3L)
                .cardNumber("4333333333333333")
                .cardTier(CardTier.STANDARD)
                .status(CardStatus.INACTIVE)
                .rewardPoints(BigDecimal.ZERO)
                .customer(customer)
                .build();
    }

    @Test
    @DisplayName("Thẻ STANDARD quẹt tại Siêu thị (GROCERY) -> Hoàn tiền 1%")
    void testStandardCardGroceryCashback() {
        when(creditCardRepository.findById(1L)).thenReturn(Optional.of(standardCard));
        when(creditCardRepository.save(any(CreditCard.class))).thenReturn(standardCard);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction tx = invocation.getArgument(0);
            tx.setId(101L);
            return tx;
        });

        PaymentRequest request = PaymentRequest.builder()
                .cardId(1L)
                .amount(new BigDecimal("1000000"))
                .category("GROCERY")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("1000000"), response.getAmount());
        assertEquals(new BigDecimal("10000.00"), response.getCashbackAmount()); // 1% của 1,000,000 = 10,000
        assertEquals(SpendingCategory.GROCERY, response.getCategory());
        assertEquals(CardTier.STANDARD, response.getCardTier());
        assertEquals(new BigDecimal("10000.00"), response.getNewRewardBalance());
    }

    @Test
    @DisplayName("Thẻ STANDARD quẹt Du lịch (TRAVEL) -> Hoàn tiền 0.5%")
    void testStandardCardTravelCashback() {
        when(creditCardRepository.findById(1L)).thenReturn(Optional.of(standardCard));
        when(creditCardRepository.save(any(CreditCard.class))).thenReturn(standardCard);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction tx = invocation.getArgument(0);
            tx.setId(102L);
            return tx;
        });

        PaymentRequest request = PaymentRequest.builder()
                .cardId(1L)
                .amount(new BigDecimal("2000000"))
                .category("TRAVEL")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("10000.00"), response.getCashbackAmount()); // 0.5% của 2,000,000 = 10,000
    }

    @Test
    @DisplayName("Thẻ PLATINUM quẹt tại Siêu thị (GROCERY) -> Hoàn tiền 3%")
    void testPlatinumCardGroceryCashback() {
        when(creditCardRepository.findById(2L)).thenReturn(Optional.of(platinumCard));
        when(creditCardRepository.save(any(CreditCard.class))).thenReturn(platinumCard);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction tx = invocation.getArgument(0);
            tx.setId(103L);
            return tx;
        });

        PaymentRequest request = PaymentRequest.builder()
                .cardId(2L)
                .amount(new BigDecimal("1000000"))
                .category("GROCERY")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("30000.00"), response.getCashbackAmount()); // 3% của 1,000,000 = 30,000
    }

    @Test
    @DisplayName("Thẻ PLATINUM quẹt Du lịch (TRAVEL) -> Hoàn tiền 5%")
    void testPlatinumCardTravelCashback() {
        when(creditCardRepository.findById(2L)).thenReturn(Optional.of(platinumCard));
        when(creditCardRepository.save(any(CreditCard.class))).thenReturn(platinumCard);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction tx = invocation.getArgument(0);
            tx.setId(104L);
            return tx;
        });

        PaymentRequest request = PaymentRequest.builder()
                .cardId(2L)
                .amount(new BigDecimal("1000000"))
                .category("TRAVEL")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("50000.00"), response.getCashbackAmount()); // 5% của 1,000,000 = 50,000
    }

    @Test
    @DisplayName("Thẻ bị khóa (Status = INACTIVE) -> Ném BusinessException HTTP Status 422")
    void testInactiveCardThrows422() {
        when(creditCardRepository.findById(3L)).thenReturn(Optional.of(inactiveCard));

        PaymentRequest request = PaymentRequest.builder()
                .cardId(3L)
                .amount(new BigDecimal("500000"))
                .category("GROCERY")
                .build();

        BusinessException exception = assertThrows(BusinessException.class, () ->
                paymentService.processPayment(request));

        assertEquals(422, exception.getCode());
        assertTrue(exception.getMessage().contains("INACTIVE"));
    }

    @Test
    @DisplayName("Category không hợp lệ -> Ném BusinessException HTTP Status 422")
    void testInvalidCategoryThrows422() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(1L)
                .amount(new BigDecimal("500000"))
                .category("GAMING_INVALID")
                .build();

        BusinessException exception = assertThrows(BusinessException.class, () ->
                paymentService.processPayment(request));

        assertEquals(422, exception.getCode());
        assertTrue(exception.getMessage().contains("không hợp lệ"));
    }
}
