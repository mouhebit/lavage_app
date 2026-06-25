import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ReferralService {
  private API_URL = 'http://localhost:8080/api/referral';

  constructor(private http: HttpClient) { }

  getReferralCode(): Observable<{code: string}> {
    return this.http.get<{code: string}>(`${this.API_URL}/code`);
  }

  applyReferralCode(code: string): Observable<any> {
    return this.http.post(`${this.API_URL}/apply/${code}`, {});
  }
}
