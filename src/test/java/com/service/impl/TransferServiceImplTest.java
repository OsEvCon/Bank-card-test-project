package com.service.impl;

import com.example.bankcards.dto.TransactionDTO;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.TransferServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransferServiceImpl transferService;

    private User testUser;
    private User testAdmin;
    private Card fromCard;
    private Card toCard;
    private Transaction testTransaction;
    private TransferRequest transferRequest;

    private static final String TEST_AES_KEY = "1234567890123456"; // 16 символов для AES-128

    @BeforeEach
    void setUp() throws Exception {
        // Установка тестового AES_KEY
        setAesKeyForTesting();

        // Настройка тестового пользователя
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("user1");
        testUser.setRoles(Set.of("USER"));

        // Настройка тестового администратора
        testAdmin = new User();
        testAdmin.setId(2L);
        testAdmin.setUsername("admin1");
        testAdmin.setRoles(Set.of("ADMIN"));

        // Настройка карты-отправителя
        fromCard = new Card();
        fromCard.setId(101L);
        fromCard.setCardNumber(encryptTestCardNumber("1234567812345678"));
        fromCard.setOwnerName("John Doe");
        fromCard.setStatus(Card.CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(1000.00));
        fromCard.setUser(testUser);

        // Настройка карты-получателя
        toCard = new Card();
        toCard.setId(102L);
        toCard.setCardNumber(encryptTestCardNumber("8765432187654321"));
        toCard.setOwnerName("John Doe");
        toCard.setStatus(Card.CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(500.00));
        toCard.setUser(testUser);

        // Настройка тестовой транзакции
        testTransaction = new Transaction();
        testTransaction.setId(1L);
        testTransaction.setFromCard(fromCard);
        testTransaction.setToCard(toCard);
        testTransaction.setAmount(BigDecimal.valueOf(200.00));
        testTransaction.setDescription("Test transfer");
        testTransaction.setTimestamp(LocalDateTime.now());
        testTransaction.setStatus(Transaction.TransactionStatus.SUCCESS);

        // Настройка запроса на перевод
        transferRequest = new TransferRequest();
        transferRequest.setFromCardId(101L);
        transferRequest.setToCardId(102L);
        transferRequest.setAmount(BigDecimal.valueOf(200.00));
        transferRequest.setDescription("Test transfer");
    }

    private void setAesKeyForTesting() throws Exception {
        ReflectionTestUtils.setField(transferService, "AES_KEY", TEST_AES_KEY);
    }

    private String encryptTestCardNumber(String cardNumber) throws Exception {
        // Реализация шифрования как в реальном сервисе
        Cipher cipher = Cipher.getInstance("AES");
        SecretKeySpec key = new SecretKeySpec(TEST_AES_KEY.getBytes(), "AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encrypted = cipher.doFinal(cardNumber.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    @Test
    void transferBetweenMyCards_Success() throws Exception {
        // Given
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(101L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(102L)).thenReturn(Optional.of(toCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);

        // When
        TransactionDTO result = transferService.transferBetweenMyCards(transferRequest, "user1");

        // Then
        assertNotNull(result);
        assertEquals(fromCard.getId(), result.getFromCardId());
        assertEquals(toCard.getId(), result.getToCardId());
        assertEquals(transferRequest.getAmount(), result.getAmount());
        assertEquals(Transaction.TransactionStatus.SUCCESS, result.getStatus());
        assertTrue(result.getFromCardMask().contains("**** **** **** 5678"));
        assertTrue(result.getToCardMask().contains("**** **** **** 4321"));

        // Проверяем что балансы обновились
        assertEquals(BigDecimal.valueOf(800.00), fromCard.getBalance()); // 1000 - 200
        assertEquals(BigDecimal.valueOf(700.00), toCard.getBalance());   // 500 + 200

        verify(cardRepository, times(2)).save(any(Card.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void transferBetweenMyCards_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        verify(cardRepository, never()).findById(anyLong());
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transferBetweenMyCards_CardNotFound_ThrowsException() {
        // Given
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(101L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transferBetweenMyCards_CardNotBelongsToUser_ThrowsException() {
        // Given
        User otherUser = new User();
        otherUser.setId(999L);
        otherUser.setRoles(Set.of("USER"));

        Card foreignCard = new Card();
        foreignCard.setId(101L);
        foreignCard.setUser(otherUser);

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(101L)).thenReturn(Optional.of(foreignCard));
        when(cardRepository.findById(102L)).thenReturn(Optional.of(toCard));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transferBetweenMyCards_FromCardNotActive_ThrowsException() {
        // Given
        fromCard.setStatus(Card.CardStatus.BLOCKED);

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(101L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(102L)).thenReturn(Optional.of(toCard));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transferBetweenMyCards_InsufficientFunds_ThrowsException() {
        // Given
        fromCard.setBalance(BigDecimal.valueOf(100.00)); // Меньше чем 200
        transferRequest.setAmount(BigDecimal.valueOf(200.00));

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(101L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(102L)).thenReturn(Optional.of(toCard));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transferBetweenMyCards_ZeroOrNegativeAmount_ThrowsException() {
        // Given
        transferRequest.setAmount(BigDecimal.ZERO); // Нулевая сумма

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(101L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(102L)).thenReturn(Optional.of(toCard));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        transferRequest.setAmount(BigDecimal.valueOf(-100.00)); // Отрицательная сумма

        assertThrows(RuntimeException.class, () ->
                transferService.transferBetweenMyCards(transferRequest, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void getMyTransactions_Success() {
        // Given
        Page<Transaction> transactionPage = new PageImpl<>(List.of(testTransaction));

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(transactionRepository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(transactionPage);

        // When
        Page<TransactionDTO> result = transferService.getMyTransactions("user1", Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        TransactionDTO dto = result.getContent().get(0);
        assertEquals(testTransaction.getId(), dto.getId());
        assertEquals(testTransaction.getAmount(), dto.getAmount());

        verify(transactionRepository, times(1)).findByUserId(eq(1L), any(Pageable.class));
    }

    @Test
    void getAllTransactions_Success() {
        // Given
        Page<Transaction> transactionPage = new PageImpl<>(List.of(testTransaction));
        when(transactionRepository.findAll(any(Pageable.class))).thenReturn(transactionPage);

        // When
        Page<TransactionDTO> result = transferService.getAllTransactions(Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(transactionRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void getTransactionById_UserAccess_Success() {
        // Given
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));

        // When
        TransactionDTO result = transferService.getTransactionById(1L, "user1");

        // Then
        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getId());
        assertEquals(testTransaction.getAmount(), result.getAmount());
    }

    @Test
    void getTransactionById_AdminAccess_Success() {
        // Given
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(testAdmin));

        // When
        TransactionDTO result = transferService.getTransactionById(1L, "admin1");

        // Then
        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getId());
    }

    @Test
    void getTransactionById_UnauthorizedAccess_ThrowsException() {
        // Given
        User otherUser = new User();
        otherUser.setId(999L);
        otherUser.setRoles(Set.of("USER"));

        // Создаем транзакцию с другими картами
        User cardOwner = new User();
        cardOwner.setId(888L);

        Card otherFromCard = new Card();
        otherFromCard.setId(999L);
        otherFromCard.setUser(cardOwner);

        Card otherToCard = new Card();
        otherToCard.setId(1000L);
        otherToCard.setUser(cardOwner);

        testTransaction.setFromCard(otherFromCard);
        testTransaction.setToCard(otherToCard);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                transferService.getTransactionById(1L, "user1"));
    }


    @Test
    void decryptLastFour_Success() throws Exception {
        // Given
        String cardNumber = "1234567812345678";
        String encrypted = encryptTestCardNumber(cardNumber);

        // Используем reflection для вызова приватного метода
        Field aesKeyField = TransferServiceImpl.class.getDeclaredField("AES_KEY");
        aesKeyField.setAccessible(true);

        // Create a new instance for testing private method
        TransferServiceImpl service = new TransferServiceImpl(
                transactionRepository, cardRepository, userRepository
        );
        aesKeyField.set(service, TEST_AES_KEY);

        // Use reflection to call private method
        java.lang.reflect.Method method = TransferServiceImpl.class.getDeclaredMethod("decryptLastFour", String.class);
        method.setAccessible(true);

        // When
        String result = (String) method.invoke(service, encrypted);

        // Then
        assertEquals("5678", result);
    }
}
