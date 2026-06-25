import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface VehicleSession {
  id: number;
  licensePlate: string;
  clientName: string;
  washType: string;
  status: string; // WAITING, IN_PROGRESS, DRYING, READY
  arrivalTime: Date;
  isReservation: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class AdminQueueService {
  private API_URL = 'http://localhost:8080/api/admin/carwash';

  constructor(private http: HttpClient) { }

  getQueue(): Observable<VehicleSession[]> {
    return this.http.get<VehicleSession[]>(`${this.API_URL}/queue`);
  }

  updateSessionStatus(sessionId: number, newStatus: string): Observable<any> {
    return this.http.put(`${this.API_URL}/session/${sessionId}/status`, { status: newStatus });
  }

  reorderQueue(orderedIds: number[]): Observable<any> {
    return this.http.put(`${this.API_URL}/queue/reorder`, { orderedIds });
  }

  verifyReservation(qrCode: string): Observable<any> {
    return this.http.get<any>(`http://localhost:8080/api/reservations/verify/${qrCode}`);
  }

  checkinReservation(reservationId: number): Observable<any> {
    return this.http.post(`${this.API_URL}/checkin`, { reservationId });
  }

  checkinManual(data: any): Observable<any> {
    return this.http.post(`${this.API_URL}/checkin`, data);
  }
}
