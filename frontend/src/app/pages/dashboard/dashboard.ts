import { Component, OnInit, ChangeDetectorRef } from '@angular/core'; // 👈 TROUXEMOS O ChangeDetectorRef DE VOLTA
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { InputTextModule } from 'primeng/inputtext';
import { DialogModule } from 'primeng/dialog';
import { TooltipModule } from 'primeng/tooltip';
import { SidebarComponent } from '../../layout/sidebar/sidebar'; 
import { TopbarComponent } from '../../layout/topbar/topbar';

import { ProductService } from '../../services/product';
import { Product } from '../../models/product';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule, 
    TableModule, 
    ButtonModule, 
    TagModule, 
    InputTextModule, 
    DialogModule, 
    FormsModule, 
    HttpClientModule, 
    TooltipModule,
    SidebarComponent,
    TopbarComponent
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  
  products: Product[] = [];
  displayDialog: boolean = false;
  
  newProduct: Product = {
    productUrl: '',
    targetPrice: 0,
    status: 'ACTIVE'
  };

  // 👇 INJETAMOS ELE DE VOLTA
  constructor(
    private productService: ProductService,
    private cd: ChangeDetectorRef 
  ) {}

  ngOnInit() {
    this.loadProducts();
  }

  loadProducts() {
    this.productService.getProducts().subscribe({
      next: (data) => {
        // 👇 O COMBO DA VITÓRIA:
        // 1. setTimeout(..., 0) tira a atualização do ciclo atual (evita o erro NG0100)
        setTimeout(() => {
            this.products = data;
            
            // 2. detectChanges() força o Angular a pintar a tela AGORA (evita a tela branca)
            this.cd.detectChanges(); 
            
            console.log("Produtos carregados e tela atualizada:", data);
        }, 0);
      },
      error: (err) => {
        if(err.status === 403) console.error('Token expirado ou inválido.');
        console.error('Erro ao buscar produtos:', err);
      }
    });
  }

  showDialog() {
    this.displayDialog = true;
    this.newProduct = {
      productUrl: '',
      targetPrice: 0,
      status: 'ACTIVE'
    };
  }

  saveProduct() {
    this.productService.createProduct(this.newProduct).subscribe({
      next: (response) => {
        console.log('Produto salvo:', response);
        
        // 1. Muda a variável
        this.displayDialog = false; 
        
        // 2. 👇 AQUI ESTÁ A CORREÇÃO:
        // Forçamos o Angular a aplicar essa mudança (fechar modal) IMEDIATAMENTE.
        // Isso resolve o problema de ter que clicar duas vezes.
        this.cd.detectChanges();
        
        // 3. Depois recarrega a lista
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
                this.products = this.products.filter(p => p.id !== product.id);
            },
            error: (err) => {
                console.error('Erro ao excluir:', err);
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