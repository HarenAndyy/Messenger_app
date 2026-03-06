package com.example.app.repository;

import com.example.app.entity.Message;
import com.example.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByReceiverAndIsReadFalse(User receiver);
    List<Message> findBySenderOrReceiver(User sender, User receiver);
    List<Message> findBySenderAndReceiver(User sender, User receiver);
    List<Message> findByReceiverOrderBySentAtDesc(User receiver);
}
