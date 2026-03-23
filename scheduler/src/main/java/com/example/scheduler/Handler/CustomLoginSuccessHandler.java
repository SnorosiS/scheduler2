package com.example.scheduler.Handler;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Entity.UserInfoEntity;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        UserInfoEntity user = (UserInfoEntity) authentication.getPrincipal();
        HttpSession session = request.getSession();
        session.setAttribute("loginUser", new UserDto(user.getUserId(), user.getUsername()));

        response.sendRedirect("/show-main");
    }
}
