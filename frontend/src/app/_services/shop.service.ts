import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  imageUrl?: string;
  stockQuantity: number;
}

@Injectable({
  providedIn: 'root'
})
export class ShopService {
  private API_URL = 'http://localhost:8080/api/shop';

  constructor(private http: HttpClient) { }

  getProductsByCarWash(carWashId: number): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.API_URL}/carwash/${carWashId}/products`);
  }
}
