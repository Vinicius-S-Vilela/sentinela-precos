package com.sentinela.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.sentinela.domain.model.User;
import com.sentinela.dto.AlertResponseDTO;
import com.sentinela.dto.CreateAlertDTO;
import com.sentinela.service.AlertService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/alerts")
@CrossOrigin(origins = "*")
public class AlertController {

	private final AlertService alertService;

	public AlertController(AlertService alertService) {
		this.alertService = alertService;
	}

	@PostMapping
	public ResponseEntity<AlertResponseDTO> create(@RequestBody @Valid CreateAlertDTO dto,
			@AuthenticationPrincipal User user) {

		AlertResponseDTO newAlert = alertService.createAlert(dto, user);

		return ResponseEntity.status(HttpStatus.CREATED).body(newAlert);
	}

	@GetMapping("/my")
    public ResponseEntity<List<AlertResponseDTO>> getMyAlerts(@AuthenticationPrincipal User user) {
        
        // Se o usuário não estiver autenticado (null), retorna 403 Forbidden
        if (user == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Chama o serviço passando o Objeto User inteiro
        List<AlertResponseDTO> list = alertService.getMyAlerts(user);
        
        return ResponseEntity.ok(list);
    }

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		alertService.deleteAlert(id);
		return ResponseEntity.noContent().build();
	}
}