package ru.skillbox.socialnetwork.dialog.dto.event;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class MessageEvent {

    private UUID userId;

    private String message;

    private LocalDateTime timestamp;
}
