package com.sentinela.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateAlertDTO {

	@NotBlank(message = "A URL do produto é obrigatória")
	private String productUrl;

	@NotNull(message = "O preço alvo é obrigatório")
	@DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
	private BigDecimal targetPrice;

	// @NotNull(message = "O ID do chat do Telegram é obrigatório") - NÃO É MAIS NECESSARIO
	private Long telegramChatId;

	public String getProductUrl() {
		return productUrl;
	}

	public void setProductUrl(String productUrl) {
		this.productUrl = productUrl;
	}

	public BigDecimal getTargetPrice() {
		return targetPrice;
	}

	public void setTargetPrice(BigDecimal targetPrice) {
		this.targetPrice = targetPrice;
	}

	public Long getTelegramChatId() {
		return telegramChatId;
	}

	public void setTelegramChatId(Long telegramChatId) {
		this.telegramChatId = telegramChatId;
	}
}