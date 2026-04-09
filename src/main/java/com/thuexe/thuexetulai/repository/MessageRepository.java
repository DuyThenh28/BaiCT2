package com.thuexe.thuexetulai.repository;

import com.thuexe.thuexetulai.model.Message;
import com.thuexe.thuexetulai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByUserOrderByTimeAsc(User user);
    List<Message> findByUserIdOrderByTimeAsc(Long userId);
}