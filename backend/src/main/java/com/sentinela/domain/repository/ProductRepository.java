package com.sentinela.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sentinela.domain.model.Product;
import com.sentinela.domain.model.User;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    //1 Busca todos os produtos APENAS do usuário logado
    //Usado na tela principal do Dashboard
    List<Product> findAllByUser(User user);

    //2 Busca por ID externo, mas só se for desse usuário
    Optional<Product> findByExternalIdAndUser(String externalId, User user);

    //3 AJUSTADO: Mesmo ajuste para a URL
    Optional<Product> findByUrlOriginalAndUser(String urlOriginal, User user);

    //4 Verifica se já existe PARA ESSE USUÁRIO
    boolean existsByUrlOriginalAndUser(String urlOriginal, User user);
}