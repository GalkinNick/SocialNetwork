package ru.skillbox.socialnetwork.dialog.dto.response;

import lombok.Builder;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dto.model.UnreadCountDto;


@Data
@Builder
public class UnreadDialogsResponse {
    private String error;
    private int timestamp;
    private UnreadCountDto data;
    private String errorDescription;
}
