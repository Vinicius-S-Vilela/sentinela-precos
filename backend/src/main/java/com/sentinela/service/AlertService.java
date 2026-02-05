package com.sentinela.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinela.domain.enums.AlertStatus;
import com.sentinela.domain.enums.Marketplace;
import com.sentinela.domain.model.PriceAlert;
import com.sentinela.domain.model.Product;
import com.sentinela.domain.repository.PriceAlertRepository;
import com.sentinela.domain.repository.ProductRepository;
import com.sentinela.dto.AlertResponseDTO;
import com.sentinela.dto.CreateAlertDTO;
import com.sentinela.dto.ScrapedProductDTO;

@Service
public class AlertService {

	private final PriceAlertRepository alertRepository;
	private final ProductRepository productRepository;
	private final CrawlerService crawlerService;

	public AlertService(PriceAlertRepository alertRepository, ProductRepository productRepository,
			CrawlerService crawlerService) {
		this.alertRepository = alertRepository;
		this.productRepository = productRepository;
		this.crawlerService = crawlerService;
	}


	@Transactional
	public AlertResponseDTO createAlert(CreateAlertDTO dto) {
		// 1. O produto já existe no banco?
        String url = dto.getProductUrl();
        Optional<Product> existingProduct = productRepository.findByUrlOriginal(url);
        
        Product product;
        if (existingProduct.isPresent()) {
            product = existingProduct.get();
        } else {
            product = new Product();
            product.setUrlOriginal(url);
            product.setMarketPlace(identifyMarketplace(url));
            product.setExternalId(UUID.randomUUID().toString());
            
            // --- 2. CHAMADA DO CRAWLER AQUI ---
            // Tenta buscar os dados reais na hora
            try {
                ScrapedProductDTO scrapedData = crawlerService.scrape(url, product.getMarketPlace());
                if (scrapedData != null) {
                    product.setName(scrapedData.getName());
                    product.setUrlImage(scrapedData.getImageUrl());
                    product.setCurrentPrice(scrapedData.getPrice());
                    product.setLastCheckAt(LocalDateTime.now());
                } else {
                    product.setName("Produto não identificado (Amazon bloqueou?)");
                }
            } catch (Exception e) {
                product.setName("Erro na sincronização");
            }
            
            product = productRepository.save(product);
        }

		// 2. O usuário já tem alerta para este produto?
		Optional<PriceAlert> existingAlert = alertRepository.findByProductAndTelegramChatId(product,
				dto.getTelegramChatId());

		PriceAlert alert;
		if (existingAlert.isPresent()) {
			// Se já existe, atualiza o preço alvo e reativa
			alert = existingAlert.get();
			alert.setTargetPrice(dto.getTargetPrice());
			alert.setStatus(AlertStatus.ACTIVE); // Reativa caso estivesse pausado
		} else {
			// Se não existe, cria um novo
			alert = new PriceAlert();
			alert.setProduct(product);
			alert.setTelegramChatId(dto.getTelegramChatId());
			alert.setTargetPrice(dto.getTargetPrice());
			alert.setStatus(AlertStatus.ACTIVE);
		}

		// 3. Salva e Retorna convertido para DTO
		PriceAlert savedAlert = alertRepository.save(alert);
		return convertToDTO(savedAlert);
	}

	public List<AlertResponseDTO> getMyAlerts(Long chatId) {
		List<PriceAlert> alerts = alertRepository.findByTelegramChatId(chatId);
		return alerts.stream().map(this::convertToDTO).collect(Collectors.toList());
	}
	
	@Transactional
	public void deleteAlert(Long id) {
		if (alertRepository.existsById(id)) {
			alertRepository.deleteById(id);
		} else {
			System.out.println("⚠️ Tentativa de excluir alerta inexistente: " + id);
		}
	}

	// Métodos Auxiliares

	private AlertResponseDTO convertToDTO(PriceAlert alert) {
		AlertResponseDTO dto = new AlertResponseDTO();

		// 1. Copia dados do Alerta
		dto.setId(alert.getId());
		dto.setTargetPrice(alert.getTargetPrice());
		dto.setStatus(alert.getStatus());
		dto.setCreatedAt(alert.getCreatedAt());

		// 2. Copia e "Achata" dados do Produto
		if (alert.getProduct() != null) {
			dto.setProductName(alert.getProduct().getName());
			dto.setProductUrl(alert.getProduct().getUrlOriginal());
			dto.setImageUrl(alert.getProduct().getUrlImage());
			dto.setCurrentPrice(alert.getProduct().getCurrentPrice());
		}

		return dto;
	}

	private Marketplace identifyMarketplace(String url) {
		if (url.contains("mercadolivre.com"))
			return Marketplace.MERCADO_LIVRE;
		if (url.contains("amazon.com"))
			return Marketplace.AMAZON;
		if (url.contains("magazineluiza.com"))
			return Marketplace.MAGALU;
		if (url.contains("shopee.com"))
			return Marketplace.SHOPEE;
		if (url.contains("aliexpress.com"))
			return Marketplace.ALIEXPRESS;
		return null;
	}
}