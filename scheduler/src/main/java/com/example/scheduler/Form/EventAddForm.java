
package com.example.scheduler.Form;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.scheduler.DTO.UserDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EventAddForm {
    // ログインユーザ
    private UserDto loginUser;

    // 予定ID
    private UUID eventId;

    // 予定タイトル
    @NotBlank
    private String eventTitle;

    // 概要（任意）
    private String outline;

    // 開始日時（datetime-local 形式）
    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startDateTime;

    // 終了日時（datetime-local 形式）
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endDateTime;
}