import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_URL = 'http://localhost:8080/api/user/dashboard/';

export interface CarWashAvailability {
  id: number;
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  capacity: number;
  currentActive: number;
  occupancyStatus: 'LOW' | 'MEDIUM' | 'HIGH' | 'FULL';
  waitTimeMinutes: number;
  distance?: number; // Calculated on frontend
}

@Injectable({
  providedIn: 'root'
})
export class UserDashboardService {
  constructor(private http: HttpClient) { }

  getStats(): Observable<any> {
    return this.http.get(API_URL + 'stats');
  }

  getAvailability(): Observable<CarWashAvailability[]> {
    return this.http.get<CarWashAvailability[]>(API_URL + 'availability');
  }

  getActiveSessions(): Observable<any[]> {
    return this.http.get<any[]>(API_URL + 'active-sessions');
  }

  getSessionDetails(sessionId: number): Observable<any> {
    return this.http.get<any>(API_URL + 'session/' + sessionId);
  }

  confirmPickup(sessionId: number): Observable<any> {
    return this.http.put(`http://localhost:8080/api/admin/carwash/session/${sessionId}/status`, { status: 'COMPLETED' });
  }
}
