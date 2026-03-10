package ru.skillbox.socialnetwork.dialog.entity;

import jakarta.persistence.*;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dto.model.MessageDto;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "dialogs")
@Data
public class DialogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Transient
    private int unreadCount;

    @Column(name = "conversation_partner_1", nullable = false)
    private UUID conversationPartner1;

    @Column(name = "conversation_partner_2", nullable = false)
    private UUID conversationPartner2;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "last_message_id", referencedColumnName = "id")
    private MessageEntity lastMessage;
}
