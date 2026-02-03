package com.sentinela.scheduler;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.sentinela.domain.enums.AlertStatus;
import com.sentinela.domain.model.PriceAlert;
import com.sentinela.domain.model.Product;
import com.sentinela.domain.repository.PriceAlertRepository;
import com.sentinela.domain.repository.ProductRepository;
import com.sentinela.dto.ScrapedProductDTO;
import com.sentinela.service.CrawlerService;
import com.sentinela.service.NotificationService;

@Component
public class PriceMonitorTask {

    private final PriceAlertRepository alertRepository;
    private final ProductRepository productRepository;
    private final CrawlerService crawlerService;
    private final NotificationService notificationService;

    public PriceMonitorTask(PriceAlertRepository alertRepository, 
                            ProductRepository productRepository, 
                            CrawlerService crawlerService,
                            NotificationService notificationService) {
        this.alertRepository = alertRepository;
        this.productRepository = productRepository;
        this.crawlerService = crawlerService;
        this.notificationService = notificationService;
    }

    // Roda a cada 30 segundos (30000ms) em DEV
    // 1800000 (30 min) em PROD
    @Scheduled(fixedRate = 1800000)
    @Transactional
    public void runPriceCheck() {
        System.out.println("⏰ [SENTINELA] Iniciando rodada de verificação de preços...");

        // 1. Busca todos os alertas que estão ATIVOS
        List<PriceAlert> activeAlerts = alertRepository.findByStatus(AlertStatus.ACTIVE);

        if (activeAlerts.isEmpty()) {
            System.out.println("💤 Nenhum alerta ativo para verificar.");
            return;
        }

        for (PriceAlert alert : activeAlerts) {
            checkAlert(alert);
        }
        
        System.out.println("✅ [SENTINELA] Rodada finalizada.");
    }

    private void checkAlert(PriceAlert alert) {
        Product product = alert.getProduct();
        
        try {
            System.out.println("🔎 Verificando: " + product.getName());
            
            // 2. Vai na Amazon buscar o preço atualizado
            ScrapedProductDTO scrapedData = crawlerService.scrape(product.getUrlOriginal(), product.getMarketPlace());

            if (scrapedData != null && scrapedData.isAvailable()) {
                BigDecimal newPrice = scrapedData.getPrice();
                
                // Atualiza o produto no banco
                product.setCurrentPrice(newPrice);
                product.setLastCheckAt(LocalDateTime.now());
                productRepository.save(product);

                // 3. Lógica do Disparo: O preço caiu para o alvo ou menos
                if (newPrice.compareTo(alert.getTargetPrice()) <= 0) {
                    sendNotification(alert, newPrice);
                }
            } else {
                System.out.println("⚠️ Produto indisponível ou erro na leitura: " + product.getName());
            }

        } catch (Exception e) {
            System.err.println("❌ Erro ao processar produto " + product.getId() + ": " + e.getMessage());
        }
    }

    private void sendNotification(PriceAlert alert, BigDecimal newPrice) {
        StringBuilder msg = new StringBuilder();
        msg.append("🚨 *PROMOÇÃO DETECTADA!* 🚨\n\n");
        msg.append("📦 *Produto:* " + alert.getProduct().getName() + "\n");
        msg.append("💰 *Preço Alvo:* R$ " + alert.getTargetPrice() + "\n");
        msg.append("🔥 *Preço ATUAL:* R$ " + newPrice + "\n\n");
        msg.append("👉 [Compre Agora](" + alert.getProduct().getUrlOriginal() + ")");

        notificationService.sendAlert(alert.getTelegramChatId(), msg.toString());
        
     // NOVO: Pausa o alerta automaticamente após o sucesso para não repetir
        System.out.println("⏸️ Pausando alerta para evitar spam.");
        alert.setStatus(AlertStatus.PAUSED); 
		alertRepository.save(alert);
	}
}