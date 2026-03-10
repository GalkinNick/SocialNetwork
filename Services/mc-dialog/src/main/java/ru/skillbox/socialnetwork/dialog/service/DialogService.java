package ru.skillbox.socialnetwork.dialog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.skillbox.socialnetwork.dialog.dto.model.DialogDto;
import ru.skillbox.socialnetwork.dialog.dto.model.MessageDto;
import ru.skillbox.socialnetwork.dialog.dto.request.MessageDataRequest;
import ru.skillbox.socialnetwork.dialog.dto.response.*;

import java.util.UUID;

public interface DialogService {

    MessageResponse updateDialog(UUID dialogId);

    DialogResponse getAllDialogs(UUID userId, Pageable pageable);

    UnreadDialogsResponse getUnreadDialogs();

    DialogDto getDialog(UUID recipientId);

    GetMessagesResponse getMessage(UUID recipientId, Pageable pageable);

    MessageDto sendMessage(MessageDataRequest messageDataRequest);

}
