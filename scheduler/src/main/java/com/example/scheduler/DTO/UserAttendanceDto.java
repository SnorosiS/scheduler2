package com.example.scheduler.DTO;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAttendanceDto {

    private UUID userId;

    private String userName;

    private List<String> attendanceStatusList;
}
