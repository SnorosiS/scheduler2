package com.example.scheduler.Form;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.scheduler.DTO.EventInfoDto;
import com.example.scheduler.DTO.PotentialEventDto;
import com.example.scheduler.DTO.UserAttendanceDto;
import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Validation.Group.AddEntryUser;
import com.example.scheduler.Validation.Group.AddPotentialDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceCheckForm {

    private UserDto loginUser;

    private EventInfoDto eventInfo;

    private List<PotentialEventDto> potentialEventList = new ArrayList<>();

    private List<UserAttendanceDto> userAttendanceList = new ArrayList<>();

    @NotNull(groups = AddPotentialDate.class, message = "{attendanceCheckForm.startDateTime.notNull}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startDateTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endDateTime;

    @NotBlank(groups = AddEntryUser.class, message = "{attendanceCheckForm.entryUserName.notBlank}")
    private String entryUserName;
}
