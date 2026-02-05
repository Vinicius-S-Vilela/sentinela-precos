import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { InputTextModule } from 'primeng/inputtext';
import { DialogModule } from 'primeng/dialog';
import { ProductService } from '../../services/product';
import { Product } from '../../models/product';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, TableModule, ButtonModule, TagModule, InputTextModule, DialogModule, FormsModule, HttpClientModule, TooltipModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  
  products: Product[] = [];

  // Controle do Modal
  displayDialog: boolean = false;

  // Objeto temporário para o formulário
  newProduct: Product = {
    productUrl: '',
    targetPrice: 0,
    telegramChatId: 5906926047,
    status: 'ACTIVE'
  };

  constructor(private productService: ProductService) {}

  ngOnInit() {
    this.loadProducts();
  }

  // Função para buscar os dados reais do Backend
  loadProducts() {
    this.productService.getProducts().subscribe({
      next: (data) => {
        this.products = data; // Atualiza a tabela com o que veio do banco
      },
      error: (err) => {
        console.error('Erro ao buscar produtos:', err);
      }
    });
  }

  // Abre o modal e reseta o formulário
  showDialog() {
    this.displayDialog = true;
    this.newProduct = {
      productUrl: '',
      targetPrice: 0,
      telegramChatId: 5906926047,
      status: 'ACTIVE'
    };
  }

  // Salva enviando para a API Java
  saveProduct() {
    this.productService.createProduct(this.newProduct).subscribe({
      next: (response) => {
        console.log('Produto salvo com sucesso:', response);
        
        this.displayDialog = false;
        this.loadProducts();
      },
      error: (err) => {
        console.error('Erro ao salvar produto:', err);
        alert('Erro ao salvar! Verifique o console.');
      }
    });
  }

  deleteProduct(product: Product) {
    if (!product.id) return;

    if(confirm('Tem certeza que deseja excluir este monitoramento?')) {
        this.productService.deleteProduct(product.id).subscribe({
            next: () => {
                // Remove da lista visualmente sem precisar recarregar tudo do servidor
                this.products = this.products.filter(p => p.id !== product.id);
                console.log('Produto excluído com sucesso');
            },
            error: (err) => {
                console.error('Erro ao excluir:', err);
                alert('Erro ao excluir alerta.');
            }
        });
    }
  }

  getSeverity(status: string): "success" | "secondary" | "info" | "warn" | "danger" | "contrast" | undefined {
    switch (status) {
      case 'ACTIVE': return 'success';
      case 'PAUSED': return 'warn';
      case 'NOTIFIED': return 'info';
      case 'FINISHED': return 'secondary';
      case 'ERROR': return 'danger';
      default: return 'secondary';
    }
  }
}