package ru.skillbox.socialnetwork.dialog.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.skillbox.socialnetwork.dialog.entity.MessageEntity;
import ru.skillbox.socialnetwork.dialog.enums.Status;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, UUID> {

    List<MessageEntity> findByDialogIdOrderByTimeDesc(UUID dialogId, Pageable pageable);

    @Query("SELECT COUNT(m) FROM MessageEntity m WHERE m.dialogId = :dialogId AND m.conversationPartner2 = :recipientId AND m.readStatus = 'SENT'")
    int countUnreadMessagesByDialogAndRecipient(@Param("dialogId") UUID dialogId, @Param("recipientId") UUID recipientId);

    @Query("SELECT COUNT(m) FROM MessageEntity m WHERE m.conversationPartner2 = :userId AND m.readStatus = 'SENT'")
    int countTotalUnreadMessagesForUser(@Param("userId") UUID userId);

    List<MessageEntity> findByDialogIdAndReadStatus(UUID dialogId, Status status);
}
