package com.example.scheduler.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.scheduler.Handler.CustomLoginSuccessHandler;
import com.example.scheduler.Handler.CustomLogoutSuccessHandler;
import com.example.scheduler.Service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {
	private final CustomUserDetailsService customUserDetailsService;
	private final CustomLoginSuccessHandler customLoginSuccessHandler;
	private final CustomLogoutSuccessHandler customLogoutSuccessHandler;

	public SecurityConfig(CustomUserDetailsService customUserDetailsService,
			CustomLoginSuccessHandler customLoginSuccessHandler,
			CustomLogoutSuccessHandler customLogoutSuccessHandler) {
		this.customUserDetailsService = customUserDetailsService;
		this.customLoginSuccessHandler = customLoginSuccessHandler;
		this.customLogoutSuccessHandler = customLogoutSuccessHandler;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(authz -> authz
						.requestMatchers("/top", "/show-user-add", "/register-user", "/guest-login",
								"/top-session-expired", "/top-logout")
						.permitAll()
						.anyRequest().authenticated())
				.formLogin(formLogin -> formLogin
						.loginPage("/top")
						.successHandler(customLoginSuccessHandler)// ←ログイン成功時の処理をカスタマイズ
						// .defaultSuccessUrl("/show-main", true)←デフォルトの成功URLを設定する場合はコメントアウトを外す
						.permitAll())
				.logout(logout -> logout
						.logoutUrl("/top-logout")
						.logoutSuccessHandler(customLogoutSuccessHandler)
						.permitAll())
				// .csrf(csrf -> csrf.disable()) // CSRF保護を無効化（必要に応じて）
				.userDetailsService(customUserDetailsService) // ここでカスタム UserDetailsService をセット
				.sessionManagement(session -> session.invalidSessionUrl("/top-session-expired?error=sessionExpired")); // ←
		// セッション切れ時のリダイレクト先
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
