package ru.skillbox.socialnetwork.dialog.dto.response;

import lombok.Builder;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dto.model.DialogDto;

@Data
@Builder
public class RecipientResponse {
    private DialogDto recipientDialog;
}
