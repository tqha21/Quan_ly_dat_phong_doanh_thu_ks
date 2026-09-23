package com.example.hotel.controller.admin;

import com.example.hotel.entity.User;
import com.example.hotel.repository.ChatMessageRepository;
import com.example.hotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/chat")
@RequiredArgsConstructor
public class AdminChatController {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @GetMapping
    public String viewChat(Model model) {
        // Get list of distinct customers who have chat history
        List<String> customerIds = chatMessageRepository.findDistinctCustomerIds();
        
        List<User> customers = customerIds.stream()
                .map(id -> userRepository.findById(id).orElse(null))
                .filter(user -> user != null)
                .collect(Collectors.toList());
                
        model.addAttribute("customers", customers);
        return "admin/chat";
    }
}
