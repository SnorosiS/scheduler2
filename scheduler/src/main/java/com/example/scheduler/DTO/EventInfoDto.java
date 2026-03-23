package com.example.scheduler.DTO;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventInfoDto {

    private UUID eventId;

    private String eventTitle;

    private String outline;
}
