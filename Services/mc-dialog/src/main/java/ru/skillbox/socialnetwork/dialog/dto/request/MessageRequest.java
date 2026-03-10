package ru.skillbox.socialnetwork.dialog.dto.request;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class MessageRequest {
    private String type;
    private UUID recipientId;
    private MessageDataRequest data;
}
