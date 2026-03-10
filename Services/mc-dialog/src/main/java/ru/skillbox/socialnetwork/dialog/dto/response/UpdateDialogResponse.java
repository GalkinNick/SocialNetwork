package ru.skillbox.socialnetwork.dialog.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateDialogResponse {
    private String error;
    private int timestamp;
    private MessageResponse data;
    private String errorDescription;
}
