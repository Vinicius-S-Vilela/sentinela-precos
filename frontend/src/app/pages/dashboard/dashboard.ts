import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { InputTextModule } from 'primeng/inputtext';
import { ProductService } from '../../services/product';
import { Product } from '../../models/product';
import { DialogModule } from 'primeng/dialog';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, TableModule, ButtonModule, TagModule, InputTextModule, DialogModule, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  
  products: Product[] = [];

  // Controle do Modal
displayDialog: boolean = false;

// Objeto temporário para o formulário
newProduct: Product = {
  name: '',
  image: '',
  price: 0,
  targetPrice: 0,
  status: 'ACTIVE',
  url: ''
};

// Abre o modal
showDialog() {
  this.displayDialog = true;
  // Reseta o formulário
  this.newProduct = { name: '', image: '', price: 0, targetPrice: 0, status: 'ACTIVE', url: '' };
}

// Salva (Mockado por enquanto)
saveProduct() {
  // Simula uma imagem aleatória só pra não ficar vazio
  this.newProduct.image = 'https://placehold.co/100'; 
  this.newProduct.name = 'Produto Monitorado (Novo)'; // Simula que o backend buscou o nome

  this.products = [this.newProduct, ...this.products];

  this.displayDialog = false; // Fecha modal
}

  constructor(private productService: ProductService) {}

  ngOnInit() {
    this.productService.getProducts().then(data => {
      this.products = data;
    });
  }

  getSeverity(status: string): "success" | "secondary" | "info" | "warn" | "danger" | "contrast" | undefined {
    switch (status) {
      case 'ACTIVE': return 'success';
      case 'PAUSED': return 'warn';
      case 'NOTIFIED': return 'info';
      default: return 'secondary';
    }
  }
}