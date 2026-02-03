package com.sentinela.service;

import java.io.IOException;
import java.math.BigDecimal;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import com.sentinela.domain.enums.Marketplace;
import com.sentinela.dto.ScrapedProductDTO;

@Service
public class CrawlerService {

    // Evitar bloqueio
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    public ScrapedProductDTO scrape(String url, Marketplace marketplace) {
        try {
            // 1. Conecta e baixa o HTML
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(10000) // 10 segundos de limite
                    .get();

            // 2. Escolher a estratégia baseada na loja
            switch (marketplace) {
                case AMAZON:
                    return scrapeAmazon(doc);
                case MERCADO_LIVRE:
                    // return scrapeMercadoLivre(doc); (Implementar depois)
                default:
                    return null;
            }

        } catch (IOException e) {
            System.err.println("Erro ao acessar URL: " + e.getMessage());
            return null;
        }
    }

    private ScrapedProductDTO scrapeAmazon(Document doc) {
        ScrapedProductDTO result = new ScrapedProductDTO();

        // 1. Título
        Element titleEl = doc.select("#productTitle").first();
        if (titleEl != null) {
            result.setName(titleEl.text().trim());
        }

        // 2. Imagem
        Element imgEl = doc.select("#landingImage").first();
        if (imgEl != null) {
            result.setImageUrl(imgEl.attr("src"));
        }

        // 3. Preço
        Element priceEl = doc.select(".a-price .a-offscreen").first();
        
        if (priceEl != null) {
            String priceText = priceEl.text();
            result.setPrice(parsePrice(priceText));
            result.setAvailable(true);
        } else {
            result.setAvailable(false);
        }

        return result;
    }

    // Método Auxiliar: Transforma o valor em reais em BigDecimal (3500.00)
    private BigDecimal parsePrice(String priceText) {
        if (priceText == null || priceText.isEmpty()) return null;

        try {
            // Remove tudo que não é número ou vírgula
            String cleanPrice = priceText.replaceAll("[^0-9,]", "");
            
            // Troca a vírgula por ponto (3500,00 -> 3500.00)
            cleanPrice = cleanPrice.replace(",", ".");
            
            return new BigDecimal(cleanPrice);
        } catch (Exception e) {
            System.err.println("Erro ao converter preço: " + priceText);
            return null;
        }
    }
}