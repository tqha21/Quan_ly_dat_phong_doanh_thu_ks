package com.example.hotel.controller.admin;

import com.example.hotel.entity.User;
import com.example.hotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository userRepository;
    private final com.example.hotel.repository.RoleRepository roleRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("pageTitle", "Người dùng");
        model.addAttribute("pageSub", "Quản lý toàn bộ tài khoản hệ thống (Admin, Staff, Customer).");
        model.addAttribute("postUrl", "/admin/users/delete/");
        return "admin/users/index";
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String listCustomers(Model model) {
        List<User> customers = userRepository.findAll().stream()
                .filter(u -> "ROLE_CUSTOMER".equals(u.getRole().getCode()))
                .collect(Collectors.toList());
        model.addAttribute("users", customers);
        model.addAttribute("pageTitle", "Khách hàng");
        model.addAttribute("pageSub", "Danh sách hồ sơ khách hàng đã đăng ký tài khoản.");
        model.addAttribute("postUrl", "/admin/customers/delete/");
        return "admin/users/index";
    }

    @GetMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public String listStaff(Model model) {
        List<User> staff = userRepository.findAll().stream()
                .filter(u -> "ROLE_STAFF".equals(u.getRole().getCode()))
                .collect(Collectors.toList());
        model.addAttribute("users", staff);
        model.addAttribute("pageTitle", "Nhân viên");
        model.addAttribute("pageSub", "Danh sách hồ sơ nhân viên hệ thống.");
        model.addAttribute("postUrl", "/admin/staff/delete/");
        return "admin/users/index";
    }

    @PostMapping("/staff/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addStaff(
            @org.springframework.web.bind.annotation.RequestParam String fullName,
            @org.springframework.web.bind.annotation.RequestParam String email,
            @org.springframework.web.bind.annotation.RequestParam String phone,
            @org.springframework.web.bind.annotation.RequestParam String password,
            RedirectAttributes redirectAttributes) {
        
        if (userRepository.existsByEmail(email)) {
            redirectAttributes.addFlashAttribute("error", "Email đã tồn tại trong hệ thống!");
            return "redirect:/admin/staff";
        }
        if (userRepository.existsByPhone(phone)) {
            redirectAttributes.addFlashAttribute("error", "Số điện thoại đã tồn tại!");
            return "redirect:/admin/staff";
        }

        User staff = new User();
        staff.setId("U" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        staff.setFullName(fullName);
        staff.setEmail(email);
        staff.setPhone(phone);
        staff.setPassword(passwordEncoder.encode(password));
        staff.setRole(roleRepository.findById("R02").orElseThrow(() -> new RuntimeException("Role STAFF not found"))); // R02 = ROLE_STAFF
        staff.setStatus("ACTIVE");

        userRepository.save(staff);
        redirectAttributes.addFlashAttribute("message", "Đã thêm nhân viên thành công!");
        return "redirect:/admin/staff";
    }

    @PostMapping({"/users/delete/{id}", "/customers/delete/{id}", "/staff/delete/{id}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String deleteUser(@PathVariable String id, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        try {
            // Kiểm tra an toàn: Staff không được xóa Admin
            User userToDelete = userRepository.findById(id).orElse(null);
            if (userToDelete != null && request.isUserInRole("ROLE_STAFF") && "ROLE_ADMIN".equals(userToDelete.getRole().getCode())) {
                redirectAttributes.addFlashAttribute("error", "Nhân viên không có quyền xóa Quản trị viên!");
                return "redirect:" + request.getHeader("Referer");
            }
            userRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Đã xóa tài khoản thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa vì tài khoản này đã có dữ liệu giao dịch!");
        }
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/admin/users");
    }
}
