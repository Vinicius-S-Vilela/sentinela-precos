package com.sentinela.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.sentinela.domain.enums.Marketplace;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.*;

@Entity
@Table(name = "tb_products")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ⚠️ ATENÇÃO: Removi o "unique = true" daqui. Leia a explicação abaixo!
	@Column(nullable = false)
	private String externalId;

	@Column(nullable = false)
	private String name;

	@Column(columnDefinition = "TEXT")
	private String urlOriginal;

	@Column(columnDefinition = "TEXT")
	private String urlImage;

	@Enumerated(EnumType.STRING)
	private Marketplace marketPlace;

	private BigDecimal currentPrice;

	private LocalDateTime lastCheckAt;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	public Product() {
	}

	public Product(String externalId, String name, String urlOriginal, Marketplace marketPlace) {
		this.externalId = externalId;
		this.name = name;
		this.urlOriginal = urlOriginal;
		this.marketPlace = marketPlace;
	}

	@PrePersist
	public void prePersist() {
		if (this.lastCheckAt == null) {
			this.lastCheckAt = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUrlOriginal() {
		return urlOriginal;
	}

	public void setUrlOriginal(String urlOriginal) {
		this.urlOriginal = urlOriginal;
	}

	public String getUrlImage() {
		return urlImage;
	}

	public void setUrlImage(String urlImage) {
		this.urlImage = urlImage;
	}

	public Marketplace getMarketPlace() {
		return marketPlace;
	}

	public void setMarketPlace(Marketplace marketPlace) {
		this.marketPlace = marketPlace;
	}

	public BigDecimal getCurrentPrice() {
		return currentPrice;
	}

	public void setCurrentPrice(BigDecimal currentPrice) {
		this.currentPrice = currentPrice;
	}

	public LocalDateTime getLastCheckAt() {
		return lastCheckAt;
	}

	public void setLastCheckAt(LocalDateTime lastCheckAt) {
		this.lastCheckAt = lastCheckAt;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}
