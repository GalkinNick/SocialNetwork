package ru.skillbox.socialnetwork.dialog.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.dto.model.DialogDto;
import ru.skillbox.socialnetwork.dialog.dto.model.MessageDto;
import ru.skillbox.socialnetwork.dialog.dto.model.UnreadCountDto;
import ru.skillbox.socialnetwork.dialog.dto.request.MessageDataRequest;
import ru.skillbox.socialnetwork.dialog.dto.response.*;
import ru.skillbox.socialnetwork.dialog.entity.DialogEntity;
import ru.skillbox.socialnetwork.dialog.entity.MessageEntity;
import ru.skillbox.socialnetwork.dialog.enums.Status;
import ru.skillbox.socialnetwork.dialog.exception.DialogNotFoundException;
import ru.skillbox.socialnetwork.dialog.exception.ServiceException;
import ru.skillbox.socialnetwork.dialog.exception.ValidationException;
import ru.skillbox.socialnetwork.dialog.repository.DialogRepository;
import ru.skillbox.socialnetwork.dialog.repository.MessageRepository;
import ru.skillbox.socialnetwork.dialog.service.DialogService;

import java.awt.*;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DialogServiceImpl implements DialogService {


    private final DialogRepository dialogRepository;

    private final MessageRepository messageRepository;

    private UUID getCurrentUserId() {
        return UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11");
    }

    @Transactional
    @Override
    public MessageResponse updateDialog(UUID dialogId) {

        dialogRepository.findById(dialogId)
                .orElseThrow(() -> new DialogNotFoundException("Dialog not found with id: " + dialogId));
        return MessageResponse.builder()
                .message("Dialog updated successfully")
                .build();
    }

    @Override
    public DialogResponse getAllDialogs(UUID userId, Pageable pageable) {
        try {

            Page<DialogEntity> dialogPage = dialogRepository.findDialogsByUserId(userId, pageable);

            List<DialogDto> dialogDtos = dialogPage.getContent().stream()
                    .map(dialog -> convertToDialogDto(dialog, userId))
                    .collect(Collectors.toList());

            return DialogResponse.builder()
                    .total(dialogPage.getTotalElements())
                    .offset(pageable.getPageNumber())
                    .perPage(pageable.getPageSize())
                    .content(dialogDtos)
                    .build();
        }
        catch (ValidationException ex){
            log.error("Validation error in getAllDialogs: {}", ex.getMessage());
            throw ex;
        }
    }


    @Override
    public UnreadDialogsResponse getUnreadDialogs() {
        try {
            UUID currentUserId = getCurrentUserId();
            int count = messageRepository.countTotalUnreadMessagesForUser(currentUserId);

            return UnreadDialogsResponse.builder()
                    .data(UnreadCountDto.builder().count(count).build())
                    .build();
        }
        catch (Exception ex){
            log.error("Error getting unread dialogs count: {}", ex.getMessage(), ex);
            throw new ServiceException("Failed to get unread dialogs count", ex);
        }
    }


    @Override
    public DialogDto  getDialog(UUID recipientId) {
        UUID currentUserId = getCurrentUserId();
        Optional<DialogEntity> dialogOptional = dialogRepository.findDialogByParticipants(currentUserId, recipientId);

        return dialogOptional.map(dialogEntity -> convertToDialogDto(dialogEntity, currentUserId))
                .orElseThrow(() -> new DialogNotFoundException(
                        "Dialog not found between current user and recipient: " + recipientId
                ));
    }


    @Override
    public GetMessagesResponse getMessage(UUID recipientId, Pageable pageable) {
        UUID currentUserId = getCurrentUserId();

        DialogEntity dialog = dialogRepository.findDialogByParticipants(currentUserId, recipientId)
                .orElseThrow(() -> new DialogNotFoundException(
                        "Dialog not found between user " + currentUserId + " and recipient " + recipientId
                ));

        List<MessageEntity> messages = messageRepository.findByDialogIdOrderByTimeDesc(dialog.getId(), pageable);
        List<MessageDto> messageDtos = messages.stream()
                .map(this::convertToMessageDto)
                .collect(Collectors.toList());

        long unreadCount = messageRepository.countUnreadMessagesByDialogAndRecipient(dialog.getId(), currentUserId);


        return GetMessagesResponse.builder()
                .total((long) messages.size())
                .totalPages(pageable.getPageSize() > 0 ? (int) Math.ceil((double) messages.size() / pageable.getPageSize()) : 1)
                .perPage(pageable.getPageSize())
                .offset(pageable.getPageNumber())
                .unreadCount(unreadCount)
                .content(messageDtos)
                .build();
    }


    @Override
    @Transactional
    public MessageDto sendMessage(MessageDataRequest messageDataRequest) {

        if (messageDataRequest.getConversationPartner1() == null ||
                messageDataRequest.getConversationPartner2() == null){
            throw new IllegalArgumentException("Conversation partners cannot be null");
        }

        UUID senderId = messageDataRequest.getConversationPartner1();
        UUID receiverId = messageDataRequest.getConversationPartner2();

        DialogEntity dialog = dialogRepository.findDialogByParticipants(senderId, receiverId)
                .orElseGet(() -> {
                    DialogEntity newDialog = new DialogEntity();
                    newDialog.setConversationPartner1(senderId);
                    newDialog.setConversationPartner2(receiverId);
                    return dialogRepository.save(newDialog);
                });

        MessageEntity message = new MessageEntity();
        message.setDialogId(dialog.getId());
        message.setTime(messageDataRequest.getTime() != null ? messageDataRequest.getTime() : Instant.now());
        message.setMessageText(messageDataRequest.getMessageText());
        message.setConversationPartner1(senderId);
        message.setConversationPartner2(receiverId);
        message.setReadStatus(messageDataRequest.getReadStatus() != null ? messageDataRequest.getReadStatus() : Status.SENT);
        if (messageDataRequest.getId() != null) {
            message.setId(messageDataRequest.getId());
        }

        message = messageRepository.save(message);

        dialog.setLastMessage(message);
        dialogRepository.save(dialog);

        return convertToMessageDto(message);
    }


    private DialogDto convertToDialogDto(DialogEntity dialog, UUID currentUserId) {
        int unreadCount = 0;
        if (dialog.getId() != null && currentUserId != null) {
            unreadCount = messageRepository.countUnreadMessagesByDialogAndRecipient(dialog.getId(), currentUserId);
        }

        MessageDto lastMessageDto = (dialog.getLastMessage() != null) ? convertToMessageDto(dialog.getLastMessage()) : null;

        return DialogDto.builder()
                .id(dialog.getId())
                .unreadCount(unreadCount)
                .conversationPartner1(dialog.getConversationPartner1())
                .conversationPartner2(dialog.getConversationPartner2())
                .lastMessage(lastMessageDto)
                .build();
    }

    private MessageDto convertToMessageDto(MessageEntity message) {
        return MessageDto.builder()
                .id(message.getId())
                .dialogId(message.getDialogId())
                .time(message.getTime())
                .messageText(message.getMessageText())
                .conversationPartner1(message.getConversationPartner1())
                .conversationPartner2(message.getConversationPartner2())
                .readStatus(message.getReadStatus())
                .stubDate(false)
                .date(null)
                .build();
    }
}
