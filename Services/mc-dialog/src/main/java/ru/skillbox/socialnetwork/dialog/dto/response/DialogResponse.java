package ru.skillbox.socialnetwork.dialog.dto.response;

import lombok.Builder;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dto.model.DialogDto;

import java.util.List;

@Data
@Builder
public class DialogResponse {
    private String error;
    private String errorDescription;
    private Long timestamp;
    private Long total;
    private Integer offset;
    private Integer perPage;
    private List<DialogDto> content;
}
