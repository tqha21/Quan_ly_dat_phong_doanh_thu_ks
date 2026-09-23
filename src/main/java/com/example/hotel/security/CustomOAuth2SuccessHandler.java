package com.example.hotel.security;

import com.example.hotel.entity.Role;
import com.example.hotel.entity.User;
import com.example.hotel.repository.RoleRepository;
import com.example.hotel.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = oauthToken.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        if (name == null) {
            name = email.split("@")[0];
        }

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            // Đăng ký tài khoản mới cho Google User
            user = new User();
            user.setId("U" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            user.setEmail(email);
            user.setFullName(name);
            
            // Password ảo ngẫu nhiên cực mạnh (vì Google User không dùng pass này)
            user.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(UUID.randomUUID().toString()));
            
            // Số điện thoại tạm thời bắt buộc UNIQUE
            user.setPhone("G_" + System.currentTimeMillis() % 1000000000);
            
            user.setStatus("ACTIVE");
            
            // Mặc định role là CUSTOMER
            Role role = roleRepository.findByCode("ROLE_CUSTOMER")
                    .orElseThrow(() -> new RuntimeException("Role ROLE_CUSTOMER not found"));
            user.setRole(role);
            
            userRepository.save(user);
        }

        // Tạo lại Authentication context với UserDetails chuẩn của hệ thống để đồng bộ
        CustomUserDetails userDetails = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        // Redirect based on role
        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isStaff = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"));

        if (isAdmin || isStaff) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/");
        }
    }
}
