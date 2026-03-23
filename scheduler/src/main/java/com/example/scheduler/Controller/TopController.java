package com.example.scheduler.Controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Form.UserAddForm;
import com.example.scheduler.Service.IdGeneratorService;
import com.example.scheduler.Service.UserAddService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class TopController {
    private static final Logger logger = LoggerFactory.getLogger(TopController.class);

    @Autowired
    private UserAddService userAddService;

    @Autowired
    IdGeneratorService idGeneratorService;

    @GetMapping("/top")
    public String showTopPage() {
        return "top";
    }

    @GetMapping("/top-logout")
    public String showTopAfterLogout(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("message") != null) {
            model.addAttribute("message", session.getAttribute("message"));
        }
        return "top";
    }

    @GetMapping("/top-session-expired")
    public String showTopPageExpired(@RequestParam(name = "error", required = false) String error, Model model) {
        if ("sessionExpired".equals(error)) {
            model.addAttribute("errorMessage", "セッションが切れました。もう一度ログインしてください。");
        }
        return "top";
    }

    @GetMapping("/show-user-add")
    public String showUserAddPage(Model model) {
        model.addAttribute("userAddForm", new UserAddForm());
        return "user_add";
    }

    @PostMapping("/register-user")
    public String registerUser(
            @Valid @ModelAttribute("userAddForm") UserAddForm userAddForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            bindingResult.getAllErrors()
                    .forEach(error -> logger.error("バリデーションエラー: " + error.getDefaultMessage()));
            return "user_add";
        }

        if (userAddService.existsByUsername(userAddForm.getUsername())) {
            model.addAttribute("error", "このユーザー名はすでに使われています");
            return "user_add";
        }

        userAddService.registerUser(userAddForm);
        model.addAttribute("message", "登録が成功しました！");
        return "top";
    }

    @GetMapping("/guest-login")
    public String guestLogin(HttpServletRequest request, HttpSession session) {
        UserDetails guestUser = User.withUsername("guest")
                .password("notUsed")
                .roles("GUEST")
                .build();

        Authentication auth = new UsernamePasswordAuthenticationToken(
                guestUser, null, guestUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        // セッションに SecurityContext を保存
        session = request.getSession(); // 必ず HttpServletRequest を使う
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext());

        System.out.println("After setAuth: " + SecurityContextHolder.getContext().getAuthentication());

        // ゲストIDを採番する
        UUID userId = idGeneratorService.createGuestId();
        // セッションにログインユーザ情報(ゲスト)を保存する
        session.setAttribute("loginUser", new UserDto(userId, "主催者(ゲスト)"));

        return "redirect:/show-main";
    }

}
