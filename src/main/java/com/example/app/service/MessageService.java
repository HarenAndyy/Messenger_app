package com.example.app.service;

import com.example.app.dto.MessageRequest;
import com.example.app.dto.MessageResponse;
import com.example.app.entity.Message;
import com.example.app.entity.User;
import com.example.app.repository.MessageRepository;
import com.example.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public MessageResponse sendMessage(MessageRequest request) {
        User sender = getCurrentUser();

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(request.getContent());
        message.setRead(false);

        message = messageRepository.save(message);

        return new MessageResponse(
                message.getId(),
                sender.getId(),
                sender.getName(),
                receiver.getId(),
                receiver.getName(),
                message.getContent(),
                message.isRead(),
                message.getSentAt()
        );
    }

    public List<MessageResponse> getUnreadMessages() {
        User currentUser = getCurrentUser();
        List<Message> messages = messageRepository.findByReceiverAndIsReadFalse(currentUser);

        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MessageResponse> getAllMyMessages() {
        User currentUser = getCurrentUser();
        List<Message> messages = messageRepository.findBySenderOrReceiver(currentUser, currentUser);

        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsRead(Long messageId) {
        User currentUser = getCurrentUser();
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getReceiver().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        message.setRead(true);
        messageRepository.save(message);
    }

    private MessageResponse convertToResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getName(),
                message.getReceiver().getId(),
                message.getReceiver().getName(),
                message.getContent(),
                message.isRead(),
                message.getSentAt()
        );
    }
}
