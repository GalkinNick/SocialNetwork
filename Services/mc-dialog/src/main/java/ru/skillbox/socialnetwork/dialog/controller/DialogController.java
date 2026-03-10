package ru.skillbox.socialnetwork.dialog.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import ru.skillbox.socialnetwork.dialog.dto.model.DialogDto;
import ru.skillbox.socialnetwork.dialog.dto.model.MessageDto;
import ru.skillbox.socialnetwork.dialog.dto.request.MessageRequest;
import ru.skillbox.socialnetwork.dialog.dto.response.*;
import ru.skillbox.socialnetwork.dialog.service.DialogService;

import java.lang.reflect.Type;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dialogs")
@RequiredArgsConstructor
@Slf4j
public class DialogController {

    private final DialogService dialogServiceImpl;

    @GetMapping("/do")
    public ResponseEntity<Void> getDialogs(){

        System.out.println(UUID.randomUUID());

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .build();
    }


    @Operation(summary = "Обновление диалога", description = "Обновляет информацию о диалоге")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Диалог успешно обновлен",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Диалог не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные параметры запроса",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PutMapping("/{dialogId}")
    public MessageResponse updateDialog(@PathVariable("dialogId") UUID dialogId){
        return dialogServiceImpl.updateDialog(dialogId);
    }



    @Operation(
            summary = "Получение всех диалогов",
            description = "Возвращает список всех диалогов для указанного пользователя с пагинацией"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Диалоги успешно получены",
                    content = @Content(schema = @Schema(implementation = DialogResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные параметры запроса (например, null userId)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping
    public DialogResponse getAll(
            @RequestParam("userId") UUID userId,
            Pageable pageable){
        return dialogServiceImpl.getAllDialogs(userId, pageable);
    }




    @Operation(
            summary = "Получение количества непрочитанных диалогов",
            description = "Возвращает общее количество непрочитанных сообщений для текущего пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Количество непрочитанных диалогов успешно получено",
                    content = @Content(schema = @Schema(implementation = UnreadDialogsResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping("/unread")
    public UnreadDialogsResponse  getUnread(){
        return dialogServiceImpl.getUnreadDialogs();
    }


    @Operation(
            summary = "Получение диалога по ID получателя",
            description = "Возвращает диалог между текущим пользователем и указанным получателем"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Диалог успешно найден",
                    content = @Content(schema = @Schema(implementation = DialogDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Диалог между пользователями не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный ID получателя (null)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping("/recipientId/{recipientId}")
    public DialogDto getDialogByRecipientId(@PathVariable("recipientId") UUID recipientId){
        return dialogServiceImpl.getDialog(recipientId);
    }



    @Operation(
            summary = "Получение сообщений диалога",
            description = "Возвращает сообщения из диалога с указанным получателем с пагинацией"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Сообщения успешно получены",
                    content = @Content(schema = @Schema(implementation = GetMessagesResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Диалог между пользователями не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные параметры запроса",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping("/message")
    public GetMessagesResponse getMessage(
            @RequestParam UUID recipientId,
            Pageable pageable){
        return dialogServiceImpl.getMessage(recipientId, pageable);
    }


    @Operation(
            summary = "Отправка сообщения",
            description = "Отправляет сообщение через WebSocket. Создает новый диалог, если он не существует"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Сообщение успешно отправлено",
                    content = @Content(schema = @Schema(implementation = MessageDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные сообщения (null параметры, пустой текст)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @MessageMapping("/chat.sendMessage")
    public MessageDto sendMessage(MessageRequest messageRequest) {
        return dialogServiceImpl.sendMessage(messageRequest.getData());
    }

}
