package ru.skillbox.socialnetwork.dialog.dto.response;

import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
@Builder
public class ErrorResponse {
    private String error;
    private String errorDescription;
    private Long timestamp;
    private HttpStatus status;
    private String path;

    public static ErrorResponse of(HttpStatus status, String error, String description, String path) {
        return ErrorResponse.builder()
                .error(error)
                .errorDescription(description)
                .timestamp(System.currentTimeMillis())
                .status(status)
                .path(path)
                .build();
    }
}
