package com.thuexe.thuexetulai.controller;

import com.thuexe.thuexetulai.model.*;
import com.thuexe.thuexetulai.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/chat")
public class ChatController {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepo;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // 📥 LOAD CHAT (giữ nguyên)
    @GetMapping
    @ResponseBody
    public List<Message> getChat(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return List.of();
        return messageRepo.findByUserOrderByTimeAsc(user);
    }

    // 📤 SEND (cũ - vẫn giữ)
    @PostMapping
    @ResponseBody
    public String sendOld(@RequestParam String content, HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "NOT_LOGIN";

        Message m = new Message();
        m.setContent(content);
        m.setTime(LocalDateTime.now());
        m.setUser(user);

        if ("ADMIN".equals(user.getRole())) {
            m.setSender("ADMIN");
        } else {
            m.setSender("USER");
        }

        messageRepo.save(m);

        return "OK";
    }

    @MessageMapping("/chat")
    public void sendRealtime(Message message) {

        System.out.println("🔥 RECEIVED MESSAGE");

        message.setTime(LocalDateTime.now());

        User user = userRepository.findById(message.getUser().getId()).orElse(null);

        if (user == null) {
            System.out.println("❌ USER NOT FOUND");
            return;
        }

        message.setUser(user);

        Message saved = messageRepo.save(message);

        Long userId = saved.getUser().getId();

        System.out.println("✅ SEND TO USER: " + userId);

        // gửi user
        messagingTemplate.convertAndSend("/topic/chat/user/" + userId, saved);

        // 🔥 gửi admin
        messagingTemplate.convertAndSend("/topic/chat/admin", saved);
    }

    @GetMapping("/history/{userId}")
    @ResponseBody
    public List<Message> getHistory(@PathVariable Long userId) {
        return messageRepo.findByUserIdOrderByTimeAsc(userId);
    }
}