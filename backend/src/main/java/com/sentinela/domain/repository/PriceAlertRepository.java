package com.sentinela.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sentinela.domain.enums.AlertStatus;
import com.sentinela.domain.model.PriceAlert;
import com.sentinela.domain.model.Product;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

	List<PriceAlert> findByStatus(AlertStatus status);

	Optional<PriceAlert> findByProductAndTelegramChatId(Product product, Long telegramChatId);

	// Lista: "Meus alertas"
	List<PriceAlert> findByTelegramChatId(Long telegramChatId);
}