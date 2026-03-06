package com.example.app.dto;

import lombok.Data;

@Data
public class ContactRequest {
    private Long contactUserId;
    private String nickname;
}
