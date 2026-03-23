package com.example.scheduler.Strategy;

import org.springframework.stereotype.Component;

@Component("RedirectAttendanceCheckError")
public class RedirectAttendanceCheckErrorStrategy implements ReturnStrategy {

    @Override
    public String getTargetPath() {
        return "redirect:/get-event-info";
    }
}
