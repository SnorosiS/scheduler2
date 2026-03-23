package com.example.scheduler.Service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.SmartValidator;

import com.example.scheduler.Form.AttendanceCheckForm;
import com.example.scheduler.Validation.Group.ValidationGroup;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ValidationService {

    private final SmartValidator validator;

    public void validate(Object target, BindingResult bindingResult, ValidationGroup StrategyKey) {
        if (StrategyKey != null) {
            validator.validate(target, bindingResult, StrategyKey.getGroupClass());
        }

        if (target instanceof AttendanceCheckForm form && StrategyKey == ValidationGroup.AddPotentialDate) {
            LocalDateTime start = form.getStartDateTime();
            LocalDateTime end = form.getEndDateTime();
            if (start != null && end != null && start.isAfter(end)) {
                bindingResult.rejectValue("startDateTime", "attendanceCheckForm.startDateTime.dateOrderInvalid",
                        "message.propertiesに該当メッセージコードがないよ");
            }
        }
    }
}
