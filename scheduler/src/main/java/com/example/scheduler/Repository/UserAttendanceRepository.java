package com.example.scheduler.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.scheduler.Entity.UserAttendanceEntity;

@Repository
public interface UserAttendanceRepository extends JpaRepository<UserAttendanceEntity, UUID> {
    List<UserAttendanceEntity> findByPotentialEventEntity_PotentialDateId(UUID potentialDateId);
}
