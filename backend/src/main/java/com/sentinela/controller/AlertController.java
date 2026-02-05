package com.sentinela.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<AlertResponseDTO> create(@RequestBody @Valid CreateAlertDTO dto) {
        AlertResponseDTO newAlert = alertService.createAlert(dto);
        // HTTP 201 (Created)
        return ResponseEntity.status(HttpStatus.CREATED).body(newAlert);
    }

    @GetMapping("/my/{chatId}")
    public ResponseEntity<List<AlertResponseDTO>> getMyAlerts(@PathVariable Long chatId) {
        List<AlertResponseDTO> list = alertService.getMyAlerts(chatId);
        return ResponseEntity.ok(list);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        alertService.deleteAlert(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }
}