package ru.skillbox.socialnetwork.dialog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import ru.skillbox.socialnetwork.dialog.entity.DialogEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DialogRepository extends JpaRepository<DialogEntity, UUID> {

    @Query(value = "SELECT d FROM DialogEntity d WHERE d.conversationPartner1 = :userId OR d.conversationPartner2 = :userId")
    Page<DialogEntity> findDialogsByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query(value = "SELECT d FROM DialogEntity d WHERE " +
            "(d.conversationPartner1 = :user1Id AND d.conversationPartner2 = :user2Id) OR " +
            "(d.conversationPartner1 = :user2Id AND d.conversationPartner2 = :user1Id)")
    Optional<DialogEntity> findDialogByParticipants(@Param("user1Id") UUID user1Id, @Param("user2Id") UUID user2Id);

/*    @Query("SELECT d FROM dialogs d WHERE d.conversationPartner1 = :recipientId OR d.conversationPartner2 = :recipientId")
    Optional<DialogEntity> findDialogByRecipientId(@Param("recipientId") UUID recipientId);*/
}
