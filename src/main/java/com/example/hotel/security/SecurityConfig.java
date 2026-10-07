package com.example.hotel.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final CustomOAuth2SuccessHandler customOAuth2SuccessHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF to allow STOMP/WebSocket without CSRF token
            .authorizeHttpRequests(authorize -> authorize
                // Các trang công khai
                .requestMatchers("/", "/home", "/rooms", "/rooms/**", "/register", "/login", "/auth/**", "/forgot-password", "/offers", "/experience", "/about", "/css/**", "/js/**", "/images/**", "/debug/**", "/api/v1/payment/**", "/ws-hotel/**").permitAll()
                // Phân quyền theo Role (Ưu tiên khai báo các đường dẫn cụ thể trước)
                .requestMatchers("/customer/**").hasAnyRole("CUSTOMER", "ADMIN")
                .requestMatchers("/admin/users", "/admin/users/**", "/admin/settings", "/admin/settings/**").hasRole("ADMIN")
                .requestMatchers("/admin/**").hasAnyRole("STAFF", "ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login") // Submit form đến URL này
                .usernameParameter("email") // Khớp với trường name="email" trong form đăng nhập
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    boolean isStaff = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"));

                    if (isAdmin || isStaff) {
                        response.sendRedirect("/admin/dashboard");
                    } else {
                        // Redirect về trang đã lưu trước khi login (ví dụ /rooms), nếu không có thì về /
                        org.springframework.security.web.savedrequest.SavedRequest savedRequest =
                            new org.springframework.security.web.savedrequest.HttpSessionRequestCache()
                                .getRequest(request, response);
                        String targetUrl = (savedRequest != null) ? savedRequest.getRedirectUrl() : "/";
                        response.sendRedirect(targetUrl);
                    }
                })
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .successHandler(customOAuth2SuccessHandler)
            )
            .exceptionHandling(config -> config
                .accessDeniedPage("/403") // Trang hiển thị khi không có quyền truy cập
            );

        http.authenticationProvider(authenticationProvider());
        
        return http.build();
    }
}
