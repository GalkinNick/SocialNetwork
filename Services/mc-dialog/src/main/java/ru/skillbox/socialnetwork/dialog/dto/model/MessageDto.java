package ru.skillbox.socialnetwork.dialog.dto.model;

import lombok.Builder;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.enums.Status;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class MessageDto {

    private UUID id;
    private UUID dialogId;
    private Instant time;
    private String messageText;
    private UUID conversationPartner1;
    private UUID conversationPartner2;
    private Status readStatus;
    private boolean stubDate;
    private String date;
}
