package com.example.scheduler.Factory;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.scheduler.Strategy.ReturnStrategy;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AttendanceCheckFactory {

    private final Map<String, ReturnStrategy> strategyMap;

    public ReturnStrategy getStrategy(String strategyKeyStr) {
        ReturnStrategy strategy = strategyMap.get(strategyKeyStr);
        if (strategy == null) {
            strategy = strategyMap.get("RedirectAttendanceCheckError");
        }
        return strategy;
    }
}
