export interface Product {
    id?: string;
    name: string;
    image: string;
    price: number;
    targetPrice: number;
    status: 'ACTIVE' | 'PAUSED' | 'NOTIFIED'; // Enum simplificado
    url: string;
}