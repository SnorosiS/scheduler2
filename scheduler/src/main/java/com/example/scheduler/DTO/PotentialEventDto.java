package com.example.scheduler.DTO;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PotentialEventDto {

    private UUID potentialDateId;

    private String potentialDateRange;
}
