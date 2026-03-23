package com.example.scheduler.Strategy;

import org.springframework.stereotype.Component;

@Component("AddEntryUser")
public class AddEntryUserStrategy implements ReturnStrategy {

    @Override
    public String getTargetPath() {
        return "redirect:/add-entry-user";
    }
}
