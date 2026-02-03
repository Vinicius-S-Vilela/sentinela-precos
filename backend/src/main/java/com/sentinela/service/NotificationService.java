package com.sentinela.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class NotificationService extends TelegramLongPollingBot {

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Value("${telegram.bot.token}")
    private String botToken;

    // Métodos Obrigatórios - Bot

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    // Método para receber mensagens (quando o usuário fala com o bot)
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            System.out.println("Mensagem recebida: " + update.getMessage().getText());
            // Pegar o ChatID do usuário automaticamente no futuro
            System.out.println("Chat ID do Usuário: " + update.getMessage().getChatId());
        }
    }

    // Método de Envio

    public void sendAlert(Long chatId, String messageText) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(messageText);
        message.setParseMode("Markdown");

        try {
            execute(message);
            System.out.println("✅ Mensagem enviada para: " + chatId);
        } catch (TelegramApiException e) {
            System.err.println("❌ Erro ao enviar Telegram: " + e.getMessage());
        }
    }
}