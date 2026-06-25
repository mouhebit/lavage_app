import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LoyaltyService {
  private API_URL = 'http://localhost:8080/api/loyalty';

  constructor(private http: HttpClient) { }

  getPoints(): Observable<number> {
    return this.http.get<number>(`${this.API_URL}/points`);
  }

  getPointsHistory(userId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/history/${userId}`);
  }
}
