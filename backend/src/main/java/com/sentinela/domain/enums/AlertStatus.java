package com.sentinela.domain.enums;

public enum AlertStatus {
    ACTIVE,     // Robô monitorando
    PAUSED,     // Usuário pausou
    EXPIRED,    // Produto indisponível (404)
    COMPLETED;  // Usuário já comprou
}