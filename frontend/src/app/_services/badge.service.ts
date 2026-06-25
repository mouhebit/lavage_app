import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BadgeService {
  private API_URL = 'http://localhost:8080/api/badges';

  constructor(private http: HttpClient) { }

  getAllBadges(): Observable<any[]> {
    return this.http.get<any[]>(this.API_URL);
  }

  getMyBadges(): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/mine`);
  }
}
