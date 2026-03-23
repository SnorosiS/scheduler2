package com.example.scheduler.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.scheduler.Entity.EventInfoEntity;

@Repository
public interface EventInfoRepository extends JpaRepository<EventInfoEntity, UUID> {

    @EntityGraph(attributePaths = { "potentialEventEntitySet", "potentialEventEntitySet.userAttendanceEntitySet" })
    Optional<EventInfoEntity> findWithPotentialEventsByEventId(UUID eventId);

    List<EventInfoEntity> findByDeleteFlgFalse();
}
