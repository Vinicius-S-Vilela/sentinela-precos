import { Injectable } from '@angular/core';
import { Product } from '../models/product';

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  constructor() { }

  // Simula um GET /products
  getProducts(): Promise<Product[]> {
    return Promise.resolve([
        {
            id: '1',
            name: 'iPhone 15 Pro Max',
            image: 'https://m.media-amazon.com/images/I/81Os1SDWpcL._AC_SX679_.jpg',
            price: 8200.00,
            targetPrice: 7900.00,
            status: 'ACTIVE',
            url: 'https://amazon.com.br/...'
        },
        {
            id: '2',
            name: 'Monitor Gamer Samsung Odyssey',
            image: 'https://m.media-amazon.com/images/I/818jj0DF-dL._AC_SX679_.jpg',
            price: 1299.00,
            targetPrice: 1100.00,
            status: 'PAUSED',
            url: 'https://amazon.com.br/...'
        },
        {
            id: '3',
            name: 'Cadeira Ergonômica Herman Miller',
            image: 'https://m.media-amazon.com/images/I/71I3fT8wOLL._AC_SY879_.jpg',
            price: 9500.00,
            targetPrice: 5000.00,
            status: 'NOTIFIED',
            url: 'https://amazon.com.br/...'
        }
    ]);
  }
}