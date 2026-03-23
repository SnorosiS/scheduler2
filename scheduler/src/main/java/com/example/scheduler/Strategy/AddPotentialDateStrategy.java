package com.example.scheduler.Strategy;

import org.springframework.stereotype.Component;

@Component("AddPotentialDate")
public class AddPotentialDateStrategy implements ReturnStrategy {

    @Override
    public String getTargetPath() {
        return "redirect:/add-potential-date";
    }
}
