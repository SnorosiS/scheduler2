package com.example.scheduler.Entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "user_attendance")
@Data
public class UserAttendanceEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "attendance_id", columnDefinition = "CHAR(36)", nullable = false)
    private UUID attendanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @ToString.Exclude
    @JoinColumn(name = "potential_date_id", nullable = false)
    private PotentialEventEntity potentialEventEntity;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "user_id", columnDefinition = "CHAR(36)", nullable = false)
    private UUID userId;

    @Column(name = "user_name", length = 30, nullable = false)
    private String userName;

    @Column(name = "entry_flg", length = 1, nullable = false)
    private String entryFlg;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "created_by", columnDefinition = "CHAR(36)", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "updated_by", columnDefinition = "CHAR(36)")
    private UUID updatedBy;

    @PrePersist
    public void prePersist() {
        this.setCreatedAtNow();
    }

    @PreUpdate
    public void preUpdate() {
        this.setUpdatedAtNow();
    }

    private void setCreatedAtNow() {
        this.createdAt = LocalDateTime.now();
    }

    private void setUpdatedAtNow() {
        this.updatedAt = LocalDateTime.now();
    }

}
