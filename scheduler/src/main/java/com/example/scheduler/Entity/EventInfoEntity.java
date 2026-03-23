package com.example.scheduler.Entity;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "event_info")
@Data
public class EventInfoEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "event_id", columnDefinition = "CHAR(36)", nullable = false)
    private UUID eventId;

    @Column(name = "event_title", length = 30, nullable = false)
    private String eventTitle;

    @Column(name = "outline", length = 100)
    private String outline;

    @Column(name = "delete_flg")
    private Boolean deleteFlg;

    @OneToMany(mappedBy = "eventInfoEntity", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<PotentialEventEntity> potentialEventEntitySet;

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

    // @PrePersist
    // public void prePersist() {
    //     this.setDeleteFlgFalse();
    //     this.setCreatedAtNow();
    // }

    // @PreUpdate
    // public void preUpdate() {
    //     this.setUpdatedAtNow();
    // }

    // private void setDeleteFlgFalse() {
    //     this.deleteFlg = false;
    // }

    // private void setCreatedAtNow() {
    //     this.createdAt = LocalDateTime.now();
    // }

    // private void setUpdatedAtNow() {
    //     this.updatedAt = LocalDateTime.now();
    // }
}
