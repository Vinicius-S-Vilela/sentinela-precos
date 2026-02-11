package com.sentinela.dto.auth;

public record RegisterDTO(String login, String password, String role, Long telegramChatId) {
}