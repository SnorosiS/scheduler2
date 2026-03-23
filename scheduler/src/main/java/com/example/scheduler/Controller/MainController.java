package com.example.scheduler.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.scheduler.Annotation.LoginRequired;
import com.example.scheduler.DTO.UserDto;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {

    @GetMapping("/show-main")
    @LoginRequired
    public String showMainPage(@RequestParam(name = "error", required = false) String error, HttpSession session,
            Model model) {
        if ("sessionExpired".equals(error)) {
            model.addAttribute("errorMessage", "予定IDのセッション情報が失われました。\n⇒再開する場合は「予定を見る」\n⇒新規登録の場合は「予定を立てる」");
        }
        // セッションから取得
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");

        // モデルに渡して画面へ
        model.addAttribute("userId", loginUser.getUserId());

        return "main";
    }
}
