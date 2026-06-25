import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OrderRequest {
  carWashId: number;
  deliveryMethod: string;
  washSessionId?: number;
  items: Array<{ productId: number; quantity: number }>;
}

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private API_URL = 'http://localhost:8080/api/orders';

  constructor(private http: HttpClient) { }

  createOrder(order: OrderRequest): Observable<any> {
    return this.http.post(this.API_URL, order);
  }

  getMyOrders(): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/mine`);
  }

  cancelOrder(orderId: number): Observable<any> {
    return this.http.put(`${this.API_URL}/${orderId}/cancel`, {});
  }
}
