import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UserProfile } from '../_models/user.model';
import { Vehicle } from '../_models/vehicle.model';

const API_URL = 'http://localhost:8080/api/users/';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  constructor(private http: HttpClient) { }

  getUserProfile(): Observable<UserProfile> {
    return this.http.get<UserProfile>(API_URL + 'profile');
  }

  updateProfile(profile: { fullName: string, phone: string, avatarUrl: string }): Observable<any> {
    return this.http.put(API_URL + 'profile', profile);
  }

  changePassword(passwords: any): Observable<any> {
    return this.http.put(API_URL + 'password', passwords);
  }

  getVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(API_URL + 'vehicles');
  }

  addVehicle(vehicle: any): Observable<Vehicle> {
    return this.http.post<Vehicle>(API_URL + 'vehicles', vehicle);
  }

  updateVehicle(id: number, vehicle: any): Observable<Vehicle> {
    return this.http.put<Vehicle>(API_URL + `vehicles/${id}`, vehicle);
  }

  deleteVehicle(id: number): Observable<any> {
    return this.http.delete(API_URL + `vehicles/${id}`);
  }

  setDefaultVehicle(id: number): Observable<any> {
    return this.http.put(API_URL + `vehicles/${id}/default`, {});
  }
}
