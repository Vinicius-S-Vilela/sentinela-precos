package com.sentinela.service;

import java.math.BigDecimal;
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
import com.sentinela.domain.model.User;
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
    public AlertResponseDTO createAlert(CreateAlertDTO dto, User user) {
        
        String url = dto.getProductUrl();

        //1 usca o produto considerando que ele pertence a ESSE usuário
        Optional<Product> existingProduct = productRepository.findByUrlOriginalAndUser(url, user);
        
        Product product;
        if (existingProduct.isPresent()) {
            product = existingProduct.get();
        } else {
            product = new Product();
            product.setUrlOriginal(url);
            product.setMarketPlace(identifyMarketplace(url));
            product.setExternalId(UUID.randomUUID().toString());
            
            //VINCULA O PRODUTO AO USUÁRIO LOGADO
            product.setUser(user); 
            
            //CRAWLER
            try {
                ScrapedProductDTO scrapedData = crawlerService.scrape(url, product.getMarketPlace());
                
                // Verifica se voltou dados E se tem nome preenchido
                if (scrapedData != null && scrapedData.getName() != null && !scrapedData.getName().isEmpty()) {
                    product.setName(scrapedData.getName());
                    product.setUrlImage(scrapedData.getImageUrl());
                    product.setCurrentPrice(scrapedData.getPrice());
                    product.setLastCheckAt(LocalDateTime.now());
                } else {
                    // SE O CRAWLER FALHAR OU AMAZON BLOQUEAR: Utiliza um nome genérico para não travar o banco
                    product.setName("Produto aguardando sincronização");
                    product.setCurrentPrice(BigDecimal.ZERO); // Preço zero indica erro na leitura
                }
            } catch (Exception e) {
                System.out.println("Erro ao rodar Crawler: " + e.getMessage());
                product.setName("Erro ao acessar site");
            }
            
            product = productRepository.save(product);
        }

        //2 Define qual ChatID usar (Prioridade: O do cadastro do User > O que veio no DTO)
        Long targetChatId = user.getTelegramChatId();
        if (targetChatId == null) {
            targetChatId = dto.getTelegramChatId(); //Fallback caso o usuário não tenha configurado no perfil
        }
        
        // Se ainda assim for nulo UTILIZA o MEU ID fixo (para não quebrar seus testes)
        if (targetChatId == null) {
            targetChatId = 5906926047L; 
        }

        //3 Verifica ou cria o alerta
        Optional<PriceAlert> existingAlert = alertRepository.findByProductAndTelegramChatId(product, targetChatId);

        PriceAlert alert;
        if (existingAlert.isPresent()) {
            alert = existingAlert.get();
            alert.setTargetPrice(dto.getTargetPrice());
            alert.setStatus(AlertStatus.ACTIVE);
        } else {
            alert = new PriceAlert();
            alert.setProduct(product);
            alert.setTelegramChatId(targetChatId);
            alert.setTargetPrice(dto.getTargetPrice());
            alert.setStatus(AlertStatus.ACTIVE);
        }

        PriceAlert savedAlert = alertRepository.save(alert);
        return convertToDTO(savedAlert);
    }

    public List<AlertResponseDTO> getMyAlerts(User user) {
        //1 Tenta pegar o ID do Telegram do usuário logado
        Long chatId = user.getTelegramChatId();

        //2 Se o usuário ainda não tiver ID configurado no banco, usa o seu ID de Admin (Fallback)
        //Farante que eu consiga ver meus dados enquanto testa
        if (chatId == null) {
            chatId = 5906926047L; 
        }

        //3 Busca os alertas no banco
        List<PriceAlert> alerts = alertRepository.findByTelegramChatId(chatId);
        return alerts.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteAlert(Long id) {
        if (alertRepository.existsById(id)) {
            alertRepository.deleteById(id);
        }
    }

    //Métodos Auxiliares

    private AlertResponseDTO convertToDTO(PriceAlert alert) {
        AlertResponseDTO dto = new AlertResponseDTO();

        dto.setId(alert.getId());
        dto.setTargetPrice(alert.getTargetPrice());
        dto.setStatus(alert.getStatus());
        dto.setCreatedAt(alert.getCreatedAt());

        if (alert.getProduct() != null) {
            dto.setProductName(alert.getProduct().getName());
            dto.setProductUrl(alert.getProduct().getUrlOriginal());
            dto.setImageUrl(alert.getProduct().getUrlImage());
            dto.setCurrentPrice(alert.getProduct().getCurrentPrice());
        }

        return dto;
    }

    private Marketplace identifyMarketplace(String url) {
        if (url == null) return null;
        if (url.contains("mercadolivre.com")) return Marketplace.MERCADO_LIVRE;
        if (url.contains("amazon.com")) return Marketplace.AMAZON;
        if (url.contains("magazineluiza.com")) return Marketplace.MAGALU;
        if (url.contains("shopee.com")) return Marketplace.SHOPEE;
        if (url.contains("aliexpress.com")) return Marketplace.ALIEXPRESS;
        return null;
    }
}