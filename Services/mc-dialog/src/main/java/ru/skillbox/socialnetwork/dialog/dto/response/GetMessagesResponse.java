package ru.skillbox.socialnetwork.dialog.dto.response;

import lombok.Builder;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dto.model.MessageDto;

import java.util.List;

@Data
@Builder
public class GetMessagesResponse {
    private String error;
    private String errorDescription;
    private Long timestamp = System.currentTimeMillis();
    private Long total;
    private Integer totalPages;
    private Integer perPage;
    private Integer offset;
    private Long unreadCount;
    private List<MessageDto> content;
}
