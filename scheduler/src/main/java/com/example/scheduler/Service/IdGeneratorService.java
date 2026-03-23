package com.example.scheduler.Service;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class IdGeneratorService {
    // ゲストIDを採番
    public UUID createGuestId() {
        UUID randomId = UUID.randomUUID();
        String prefix = "00000000";
        UUID newGuestId = UUID.fromString(prefix + randomId.toString().substring(8));
        return newGuestId;
    }

    // ユーザIDを採番
    public UUID createUserId() {
        UUID randomId = UUID.randomUUID();
        String prefix = "11111111";
        UUID newUserId = UUID.fromString(prefix + randomId.toString().substring(8));
        return newUserId;
    }

    // 予定IDを採番
    public UUID createEventId() {
        UUID randomId = UUID.randomUUID();
        String prefix = "aaaaaaaa";
        UUID newEventId = UUID.fromString(prefix + randomId.toString().substring(8));
        return newEventId;
    }

    // 開催日IDを採番
    public UUID createPotentialDateId() {
        UUID randomId = UUID.randomUUID();
        String prefix = "bbbbbbbb";
        UUID newPotentialDateId = UUID.fromString(prefix + randomId.toString().substring(8));
        return newPotentialDateId;
    }

    // 出欠IDを採番
    public UUID createAttendanceId() {
        UUID randomId = UUID.randomUUID();
        String prefix = "cccccccc";
        UUID newAttendanceId = UUID.fromString(prefix + randomId.toString().substring(8));
        return newAttendanceId;
    }
}
