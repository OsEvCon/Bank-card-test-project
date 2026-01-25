package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Card.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    // Найти все карты пользователя с пагинацией
    Page<Card> findByUserId(Long userId, Pageable pageable);

    // Найти активные карты пользователя
    List<Card> findByUserIdAndStatus(Long userId, CardStatus status);

    // Найти карту по номеру (для проверки уникальности)
    Optional<Card> findByCardNumber(String cardNumber);

    // Поиск с фильтрацией
    @Query("SELECT c FROM Card c WHERE c.user.id = :userId " +
            "AND (:status IS NULL OR c.status = :status) " +
            "AND (:ownerName IS NULL OR LOWER(c.ownerName) LIKE LOWER(CONCAT('%', :ownerName, '%')))")
    Page<Card> findWithFilters(@Param("userId") Long userId,
                               @Param("status") CardStatus status,
                               @Param("ownerName") String ownerName,
                               Pageable pageable);

    List<Card> findByStatus(CardStatus status);
}
