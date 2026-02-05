import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Product } from '../models/product';

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  // Local: http://localhost:8080
  // Render: https://sentinela-precos.onrender.com
  private apiUrl = 'http://localhost:8080/api/alerts';

  private myChatId = 5906926047;
  constructor(private http: HttpClient) { }

  // 1. GET: Busca lista do Backend (AlertResponseDTO[])
  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.apiUrl}/my/${this.myChatId}`);
  }

  // 2. POST: Envia o CreateAlertDTO { productUrl, targetPrice, telegramChatId }
  createProduct(product: Product): Observable<any> {
    const payload = {
      productUrl: product.productUrl,
      targetPrice: product.targetPrice,
      telegramChatId: product.telegramChatId
    };
    return this.http.post(this.apiUrl, payload);
  }

  // 3.0 DELETE: Deleta um alerta pelo ID
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}