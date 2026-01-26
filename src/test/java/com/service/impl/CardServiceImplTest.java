package com.service.impl;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    private User testUser;
    private User testAdmin;
    private Card testCard;
    private CreateCardRequest createCardRequest;

    private static final String TEST_AES_KEY = "1234567890123456";

    @BeforeEach
    void setUp() {
        //Установка AES_KEY для тестов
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

        // Настройка тестовой карты
        testCard = new Card();
        testCard.setId(1L);
        testCard.setCardNumber("encryptedCardNumber123");
        testCard.setOwnerName("John Doe");
        testCard.setExpiryDate(LocalDate.now().plusYears(2));
        testCard.setStatus(Card.CardStatus.ACTIVE);
        testCard.setBalance(BigDecimal.valueOf(1000.00));
        testCard.setUser(testUser);

        // Настройка запроса на создание карты
        createCardRequest = new CreateCardRequest();
        createCardRequest.setUserId(1L);
        createCardRequest.setCardNumber("1234567812345678");
        createCardRequest.setOwnerName("John Doe");
        createCardRequest.setExpiryDate(LocalDate.now().plusYears(2));
        createCardRequest.setInitialBalance(BigDecimal.valueOf(500.00));
    }

    private void setAesKeyForTesting() {
         ReflectionTestUtils.setField(cardService, "AES_KEY", TEST_AES_KEY);
    }

    @Test
    void createCard_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(cardRepository.findByCardNumber(anyString())).thenReturn(Optional.empty());
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        // When
        CardDTO result = cardService.createCard(createCardRequest, "user1");

        // Then
        assertNotNull(result);
        assertEquals(testCard.getOwnerName(), result.getOwnerName());
        assertEquals(testCard.getBalance(), result.getBalance());
        verify(userRepository, times(1)).findById(1L);
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void createCard_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () ->
                cardService.createCard(createCardRequest, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void getCardById_UserAccess_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));

        // When
        CardDTO result = cardService.getCardById(1L, "user1");

        // Then
        assertNotNull(result);
        assertEquals(testCard.getId(), result.getId());
        assertTrue(result.getMaskedCardNumber().contains("****"));
    }

    @Test
    void getCardById_AdminAccess_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(testAdmin));

        // When
        CardDTO result = cardService.getCardById(1L, "admin1");

        // Then
        assertNotNull(result);
        assertEquals(testCard.getId(), result.getId());
    }

    @Test
    void getCardById_UnauthorizedAccess_ThrowsException() {
        // Given
        User otherUser = new User();
        otherUser.setId(999L);
        otherUser.setRoles(Set.of("USER"));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("otherUser")).thenReturn(Optional.of(otherUser));

        // When & Then
        assertThrows(AccessDeniedException.class, () ->
                cardService.getCardById(1L, "otherUser"));
    }

    @Test
    void getUserCards_Success() {
        // Given
        Page<Card> cardPage = new PageImpl<>(List.of(testCard));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(cardPage);

        // When
        Page<CardDTO> result = cardService.getUserCards("user1", Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(userRepository, times(1)).findByUsername("user1");
    }

    @Test
    void blockCard_AdminAccess_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(testAdmin));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        // When
        CardDTO result = cardService.blockCard(1L, "admin1");

        // Then
        assertNotNull(result);
        assertEquals(Card.CardStatus.BLOCKED, result.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void blockCard_NonAdminAccess_ThrowsException() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                cardService.blockCard(1L, "user1"));

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void activateCard_AdminAccess_Success() {
        // Given
        testCard.setStatus(Card.CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(testAdmin));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        // When
        CardDTO result = cardService.activateCard(1L, "admin1");

        // Then
        assertNotNull(result);
        assertEquals(Card.CardStatus.ACTIVE, result.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void requestBlockCard_UserAccess_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        // When
        CardDTO result = cardService.requestBlockCard(1L, "user1");

        // Then
        assertNotNull(result);
        assertEquals(Card.CardStatus.PENDING_BLOCK, result.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void deleteCard_AdminAccess_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(testAdmin));

        // When
        cardService.deleteCard(1L, "admin1");

        // Then
        verify(cardRepository, times(1)).delete(testCard);
    }

    @Test
    void getAllCards_AdminAccess_Success() {
        // Given
        Page<Card> cardPage = new PageImpl<>(List.of(testCard));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(testAdmin));
        when(cardRepository.findAll(any(Pageable.class))).thenReturn(cardPage);

        // When
        Page<CardDTO> result = cardService.getAllCards(Pageable.unpaged(), "admin1");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getAllCards_NonAdminAccess_ThrowsException() {
        // Given
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                cardService.getAllCards(Pageable.unpaged(), "user1"));

        verify(cardRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void checkExpiredCards_ExpiredCard_UpdatesStatus() {
        // Given
        Card expiredCard = new Card();
        expiredCard.setId(2L);
        expiredCard.setStatus(Card.CardStatus.ACTIVE);
        expiredCard.setExpiryDate(LocalDate.now().minusDays(1));

        List<Card> activeCards = List.of(expiredCard);
        when(cardRepository.findByStatus(Card.CardStatus.ACTIVE)).thenReturn(activeCards);

        // When
        cardService.checkExpiredCards();

        // Then
        verify(cardRepository, times(1)).save(expiredCard);
        assertEquals(Card.CardStatus.EXPIRED, expiredCard.getStatus());
    }

    @Test
    void checkExpiredCards_NonExpiredCard_NoUpdate() {
        // Given
        Card activeCard = new Card();
        activeCard.setId(3L);
        activeCard.setStatus(Card.CardStatus.ACTIVE);
        activeCard.setExpiryDate(LocalDate.now().plusDays(1));

        List<Card> activeCards = List.of(activeCard);
        when(cardRepository.findByStatus(Card.CardStatus.ACTIVE)).thenReturn(activeCards);

        // When
        cardService.checkExpiredCards();

        // Then
        verify(cardRepository, never()).save(activeCard);
        assertEquals(Card.CardStatus.ACTIVE, activeCard.getStatus());
    }
}

