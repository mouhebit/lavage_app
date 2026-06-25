import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_URL = 'http://localhost:8080/api/admin/onboarding';

@Injectable({
  providedIn: 'root'
})
export class AdminOnboardingService {

  constructor(private http: HttpClient) { }

  getStationsToConfigure(): Observable<any> {
    return this.http.get(API_URL + '/stations');
  }

  configureStation(id: number, config: any): Observable<any> {
    return this.http.post(API_URL + '/configure/' + id, config);
  }
}
