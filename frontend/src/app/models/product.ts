export interface Product {
    id?: number;
    productName?: string;
    productUrl: string;
    imageUrl?: string;
    currentPrice?: number;
    targetPrice: number;
    telegramChatId?: number;
    status?: 'ACTIVE' | 'PAUSED' | 'FINISHED' | 'ERROR'; // Java: AlertStatus
    createdAt?: string;
}