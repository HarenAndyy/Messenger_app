package com.example.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ContactResponse {
    private Long id;
    private Long contactUserId;
    private String contactUserName;
    private String contactUserEmail;
    private String nickname;
    private LocalDateTime createdAt;
}
