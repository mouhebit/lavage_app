package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ActivityLogResponse {
    private Long id;
    private String action;
    private String targetType;
    private Long targetId;
    private String details;
    private LocalDateTime performedAt;
    private String performedBy;
}
