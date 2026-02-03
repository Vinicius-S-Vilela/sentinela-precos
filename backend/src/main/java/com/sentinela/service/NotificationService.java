package com.sentinela.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class NotificationService extends TelegramLongPollingBot {

	private final String botUsername;

	public NotificationService(@Value("${telegram.bot.token}") String botToken,
			@Value("${telegram.bot.username}") String botUsername) {
		super(botToken);
		this.botUsername = botUsername;
	}

	@Override
	public String getBotUsername() {
		return botUsername;
	}

	@Override
	public void onUpdateReceived(Update update) {
		if (update.hasMessage() && update.getMessage().hasText()) {
			System.out.println("Mensagem recebida: " + update.getMessage().getText());
			System.out.println("Chat ID do Usuário: " + update.getMessage().getChatId());
		}
	}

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