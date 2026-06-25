import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface WashType {
  id: number;
  name: string;
  price: number;
  durationMinutes: number;
}

export interface CarWash {
  id: number;
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  occupancy: 'LOW' | 'MEDIUM' | 'HIGH'; // Calculé ou simulé
}

@Injectable({
  providedIn: 'root'
})
export class CarWashService {
  private API_URL = 'http://localhost:8080/api/carwashes';

  constructor(private http: HttpClient) { }

  getAll(): Observable<CarWash[]> {
    return this.http.get<CarWash[]>(this.API_URL);
  }

  getWashTypes(carWashId: number): Observable<WashType[]> {
    return this.http.get<WashType[]>(`${this.API_URL}/${carWashId}/washtypes`);
  }
}
