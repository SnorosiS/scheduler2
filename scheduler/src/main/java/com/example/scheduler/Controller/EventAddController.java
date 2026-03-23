package com.example.scheduler.Controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.scheduler.Annotation.EventIdRequired;
import com.example.scheduler.Annotation.LoginRequired;
import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Form.EventAddForm;
import com.example.scheduler.Service.EventAddService;
import com.example.scheduler.Service.IdGeneratorService;

import jakarta.servlet.http.HttpSession;

@Controller
public class EventAddController {

    @Autowired
    private IdGeneratorService idGeneratorService;

    @Autowired
    private EventAddService eventAddService;

    @GetMapping("/show-event-add")
    @LoginRequired
    public String showEventAddPage(HttpSession session, Model model) {
        // セッションからログインユーザ情報を取得
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        // 予定ID採番
        UUID eventId = idGeneratorService.createEventId();
        // セッションに予定IDを保存
        session.setAttribute("eventId", eventId);
        // 空フォーム作成
        EventAddForm eventAddForm = eventAddService.createEmptyForm(loginUser, eventId);
        // 空フォーム送信
        model.addAttribute("eventAddForm", eventAddForm);
        return "event_add";
    }

    @PostMapping("/register-event")
    @LoginRequired
    @EventIdRequired
    public String createEvent(HttpSession session, @ModelAttribute EventAddForm form) {

        /**
         * デバッグ確認
         * System.out.println("ログインユーザ: " + form.getLoginUser());
         * System.out.println("予定ID: " + form.getEventId());
         * System.out.println("タイトル: " + form.getEventTitle());
         * System.out.println("開始日時: " + form.getStartDateTime());
         **/

        // 登録処理呼び出し
        eventAddService.registerEvent(form);

        return "redirect:/get-event-info";
    }

}
