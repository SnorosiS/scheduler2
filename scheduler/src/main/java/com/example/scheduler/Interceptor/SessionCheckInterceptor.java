package com.example.scheduler.Interceptor;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.scheduler.Annotation.EventIdRequired;
import com.example.scheduler.Annotation.LoginRequired;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class SessionCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) throws Exception {

        // コントローラーメソッド以外（静的ファイルなど）は無視
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // アノテーションがついているかチェック
        if (handlerMethod.hasMethodAnnotation(LoginRequired.class)) {
            HttpSession session = request.getSession(false);
            Object loginUser = session != null ? session.getAttribute("loginUser") : null;

            if (loginUser == null) {
                response.sendRedirect("/top-session-expired?error=sessionExpired"); // ログインユーザのセッション切れ時はトップへ
                return false; // 処理を中断！
            }

        }

        // アノテーションがついているかチェック
        if (handlerMethod.hasMethodAnnotation(EventIdRequired.class)) {
            HttpSession session = request.getSession(false);
            Object eventId = session != null ? session.getAttribute("eventId") : null;

            if (eventId == null) {
                response.sendRedirect("/show-main?error=sessionExpired"); // 予定IDのセッション切れ時はメインへ
                return false; // 処理を中断！
            }

        }

        return true; // 通過OK
    }
}
