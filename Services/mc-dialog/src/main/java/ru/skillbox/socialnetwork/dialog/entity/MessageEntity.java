package ru.skillbox.socialnetwork.dialog.entity;

import jakarta.persistence.*;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.enums.Status;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "messages")
@Data
public class MessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "dialog_id", nullable = false)
    private UUID dialogId;

    @Column(name = "send_time", nullable = false)
    private Instant time;

    @Lob
    @Column(name = "message_text", nullable = false)
    private String messageText;

    @Column(name = "conversation_partner_1", nullable = false)
    private UUID conversationPartner1;

    @Column(name = "conversation_partner_2", nullable = false)
    private UUID conversationPartner2;

    @Enumerated(EnumType.STRING)
    @Column(name = "read_status", columnDefinition = "ENUM('SENT', 'READ')", nullable = false)
    private Status readStatus;

    @Column(name = "stub_date")
    private boolean stubDate;

    @Column(name = "date")
    private String date;
}
