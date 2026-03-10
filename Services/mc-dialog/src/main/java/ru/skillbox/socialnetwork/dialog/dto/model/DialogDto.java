package ru.skillbox.socialnetwork.dialog.dto.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class DialogDto {

    private UUID id;
    private int unreadCount;
    private UUID conversationPartner1;
    private UUID conversationPartner2;
    private MessageDto lastMessage;
}
