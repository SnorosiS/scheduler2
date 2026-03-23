package com.example.scheduler.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.scheduler.Entity.PotentialEventEntity;

@Repository
public interface PotentialEventRepository extends JpaRepository<PotentialEventEntity, UUID> {

    @EntityGraph(attributePaths = { "userAttendanceEntitySet" })
    List<PotentialEventEntity> findByEventInfoEntity_EventId(UUID eventId);
}
