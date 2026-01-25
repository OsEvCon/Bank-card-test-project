package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.ErrorResponse;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Card Operations", description = "Операции с картами")
public class CardController {

    private final CardService cardService;

    // === ADMIN ENDPOINTS ===

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Создание новой карты",
            description = "Возвращает данные созданной карты"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Карта успешно создана"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Недостаточно прав (требуется роль ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "409",
                    description = "Номер карты уже существует",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    public ResponseEntity<CardDTO> createCard(
            @Valid @RequestBody CreateCardRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.createCard(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @Operation(
            summary = "Получение списка всех карт",
            description = "Возвращает данные всех карт существующих в базе данных"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Все карты найдены и переданы"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Недостаточно прав (требуется роль ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CardDTO>> getAllCards(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        Page<CardDTO> cards = cardService.getAllCards(pageable, userDetails.getUsername());
        return ResponseEntity.ok(cards);
    }

    @Operation(
            summary = "Блокирование карты",
            description = "Возвращает данные заблокированной карты"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта заблокирована"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты или карта уже заблокирована",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Недостаточно прав (требуется роль ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @PostMapping("/{cardId}/block")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardDTO> blockCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.blockCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }

    @Operation(
            summary = "Активация карты",
            description = "Возвращает данные активированной карты"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта активирована"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты или карта уже активирована",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Недостаточно прав (требуется роль ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @PostMapping("/{cardId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardDTO> activateCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.activateCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }

    @Operation(
            summary = "Удаление карты",
            description = "Возвращает пустой ответ"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Карта удалена"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Недостаточно прав (требуется роль ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @DeleteMapping("/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        cardService.deleteCard(cardId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    // === USER ENDPOINTS ===

    @Operation(
            summary = "Получение списка карт принадлежащих клиенту",
            description = "Возвращает данные карт клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Все карты найдены и переданы"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<CardDTO>> getMyCards(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        Page<CardDTO> cards = cardService.getUserCards(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(cards);
    }

    @Operation(
            summary = "Получение карты по ID",
            description = "Возвращает данные карты"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта найдена и передана"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Карта не принадлежит пользователю",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @GetMapping("/{cardId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CardDTO> getCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.getCardById(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }

    @Operation(
            summary = "Запрос на блокировку карты",
            description = "Возвращает данные карты с установленным статусом PENDING_BLOCK"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта найдена, статус PENDING_BLOCK установлен"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные карты",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "401",
                    description = "Требуется аутентификация",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "403",
                    description = "Недостаточно прав (Карта не принадлежит пользователю)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    ))
    })
    @PostMapping("/{cardId}/request-block")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CardDTO> requestBlockCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.requestBlockCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }
}
