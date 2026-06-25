import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Product } from './shop.service';

const API_URL = 'http://localhost:8080/api/shop';

@Injectable({
  providedIn: 'root'
})
export class AdminProductService {
  constructor(private http: HttpClient) { }

  getProductsByCarWash(carWashId: number): Observable<Product[]> {
    return this.http.get<Product[]>(`${API_URL}/carwash/${carWashId}/products`);
  }

  addProduct(product: any): Observable<Product> {
    return this.http.post<Product>(`${API_URL}/products`, product);
  }

  updateProduct(id: number, product: any): Observable<Product> {
    return this.http.put<Product>(`${API_URL}/products/${id}`, product);
  }

  deleteProduct(id: number): Observable<any> {
    return this.http.delete(`${API_URL}/products/${id}`);
  }
}
