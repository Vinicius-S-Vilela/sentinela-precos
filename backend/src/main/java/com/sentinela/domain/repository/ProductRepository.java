package com.sentinela.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sentinela.domain.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	// SELECT * FROM tb_products WHERE external_id = ?
	Optional<Product> findByExternalId(String externalId);

	// SELECT * FROM tb_products WHERE url_original = ?
	Optional<Product> findByUrlOriginal(String urlOriginal);

	boolean existsByUrlOriginal(String urlOriginal);
}