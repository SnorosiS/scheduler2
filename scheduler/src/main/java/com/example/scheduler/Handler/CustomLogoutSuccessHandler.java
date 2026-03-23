package com.example.scheduler.Handler;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException {
        // 古いセッション破棄済み。ここで新しいセッション作って入れる。
        HttpSession newSession = request.getSession(true);

        // 新しいセッションを明示的に作る（セッションIDの不正扱いを防ぐ）
        newSession.setAttribute("message", "ログアウトしました。");
        System.out.println("ここまできてるよ～");

        // 通常のリダイレクト
        response.sendRedirect("/top-logout");
    }
}