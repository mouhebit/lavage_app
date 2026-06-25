import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Expense {
  id?: number;
  category: string;
  amount: number;
  description: string;
  date: string;
}

@Injectable({
  providedIn: 'root'
})
export class AdminFinanceService {
  private API_URL = 'http://localhost:8080/api/admin/finance';
  private DASHBOARD_URL = 'http://localhost:8080/api/admin/dashboard';

  constructor(private http: HttpClient) { }

  getDailyReport(date: string): Observable<any> {
    return this.http.get<any>(`${this.API_URL}/daily-report?date=${date}`);
  }

  getMonthlyReport(year: number, month: number): Observable<any> {
    return this.http.get<any>(`${this.API_URL}/monthly-report?year=${year}&month=${month}`);
  }

  getDailyRevenue(carWashId: number, date: string): Observable<any> {
    return this.http.get<any>(`${this.API_URL}/daily-revenue/${carWashId}?date=${date}`);
  }

  getMonthlyRevenue(carWashId: number, year: number, month: number): Observable<any> {
    return this.http.get<any>(`${this.API_URL}/monthly-revenue/${carWashId}?year=${year}&month=${month}`);
  }

  getExpenses(): Observable<Expense[]> {
    return this.http.get<Expense[]>(`${this.API_URL}/expenses`);
  }

  addExpense(expense: Expense): Observable<Expense> {
    return this.http.post<Expense>(`${this.API_URL}/expenses`, expense);
  }

  // Dashboard Endpoints
  getTodayKpis(carWashId: number): Observable<any> {
    return this.http.get<any>(`${this.DASHBOARD_URL}/today?carWashId=${carWashId}`);
  }

  getRevenueEvolution(carWashId: number): Observable<any> {
    return this.http.get<any>(`${this.DASHBOARD_URL}/evolution?carWashId=${carWashId}`);
  }

  getRepartition(carWashId: number): Observable<any> {
    return this.http.get<any>(`${this.DASHBOARD_URL}/repartition?carWashId=${carWashId}`);
  }

  getPeakHours(carWashId: number): Observable<any> {
    return this.http.get<any>(`${this.DASHBOARD_URL}/peak-hours?carWashId=${carWashId}`);
  }
}
