package com.lavage.app.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "superadmin_activity_logs")
@Getter
@Setter
@NoArgsConstructor
public class SuperAdminActivityLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;        // e.g. CREATE_CARWASH, SUSPEND_STATION, RENEW_SUBSCRIPTION
    private String targetType;    // CARWASH, USER, SUBSCRIPTION
    private Long targetId;
    private String details;
    private LocalDateTime performedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    public SuperAdminActivityLog(String action, String targetType, Long targetId,
                                  String details, User performedBy) {
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.performedBy = performedBy;
        this.performedAt = LocalDateTime.now();
    }
}
