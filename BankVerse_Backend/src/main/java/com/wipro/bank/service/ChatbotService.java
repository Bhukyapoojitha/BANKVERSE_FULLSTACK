package com.wipro.bank.service;

import com.wipro.bank.dto.*;



public interface ChatbotService {

    ChatResponse chat(String userEmail, String message);

}