package com.wipro.bank.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
public class ChatResponse {
    private String message;
    private LocalDateTime timestamp;
}
