package ru.skillbox.socialnetwork.dialog.dto.request;

import lombok.Builder;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.enums.Status;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class MessageDataRequest {
    private Instant time;
    private UUID conversationPartner1;
    private UUID conversationPartner2;
    private String messageText;
    private Status readStatus;
    private UUID id;
    private UUID dialogId;
}
