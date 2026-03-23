package com.example.scheduler.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.scheduler.Annotation.LoginRequired;
import com.example.scheduler.Entity.EventInfoEntity;
import com.example.scheduler.Repository.EventInfoRepository;

@Controller

public class EventListController {

    @Autowired
    private EventInfoRepository eventInfoRepository;

    @GetMapping("/show-event-list")
    @LoginRequired
    public String showEventListPage(Model model) {
        List<EventInfoEntity> eventList = eventInfoRepository.findByDeleteFlgFalse();
        model.addAttribute("events", eventList);
        return "event-list";
    }
}