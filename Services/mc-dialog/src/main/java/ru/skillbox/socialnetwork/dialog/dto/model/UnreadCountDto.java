package ru.skillbox.socialnetwork.dialog.dto.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UnreadCountDto {
    private int count;
}
