import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

const API = 'http://localhost:8080/api/admin/dashboard';
const FINANCE_API = 'http://localhost:8080/api/finance';
const SESSION_API = 'http://localhost:8080/api/sessions';
const SHIFT_API = 'http://localhost:8080/api/shifts';
const BOOKING_API = 'http://localhost:8080/api/bookings';

@Injectable({ providedIn: 'root' })
export class AdminDashboardService {
  constructor(private http: HttpClient) {}

  /** Retourne les lavages de l'admin connecté */
  getMyCarWashes(): Observable<any[]> {
    return this.http.get<any[]>(`${API}/my-carwashes`);
  }

  /** KPIs du jour pour un lavage */
  getTodayStats(carWashId: number): Observable<any> {
    return this.http.get<any>(`${API}/today`, { params: { carWashId: carWashId.toString() } });
  }

  /** Évolution CA 7 jours */
  getRevenueEvolution(carWashId: number): Observable<any> {
    return this.http.get<any>(`${API}/evolution`, { params: { carWashId: carWashId.toString() } });
  }

  /** Répartition par type de lavage */
  getWashTypeRepartition(carWashId: number): Observable<any> {
    return this.http.get<any>(`${API}/repartition`, { params: { carWashId: carWashId.toString() } });
  }

  /** Heures de pointe */
  getPeakHours(carWashId: number): Observable<any> {
    return this.http.get<any>(`${API}/peak-hours`, { params: { carWashId: carWashId.toString() } });
  }

  /** Historique sessions avec filtres */
  getSessions(carWashId: number, filters: any): Observable<any[]> {
    let params = new HttpParams().set('carWashId', carWashId.toString());
    if (filters.date)     params = params.set('date', filters.date);
    if (filters.dateFrom) params = params.set('dateFrom', filters.dateFrom);
    if (filters.dateTo)   params = params.set('dateTo', filters.dateTo);
    if (filters.hourFrom !== null && filters.hourFrom !== undefined) params = params.set('hourFrom', filters.hourFrom.toString());
    if (filters.hourTo !== null && filters.hourTo !== undefined)     params = params.set('hourTo', filters.hourTo.toString());
    return this.http.get<any[]>(`${API}/sessions`, { params });
  }

  /** Finance quotidienne */
  getDailyFinance(carWashId: number, date: string): Observable<any> {
    return this.http.get<any>(`${FINANCE_API}/daily-revenue/${carWashId}`, { params: { date } });
  }

  /** Finance mensuelle */
  getMonthlyFinance(carWashId: number, year: number, month: number): Observable<any> {
    return this.http.get<any>(`${FINANCE_API}/monthly-revenue/${carWashId}`, {
      params: { year: year.toString(), month: month.toString() }
    });
  }

  /** Ajouter une dépense */
  addExpense(carWashId: number, category: string, amount: number, description: string, date: string): Observable<any> {
    return this.http.post<any>(`${FINANCE_API}/expenses`, {
      carWashId: carWashId.toString(), category, amount: amount.toString(), description, date
    });
  }

  /** Sessions actives */
  getActiveSessions(carWashId: number): Observable<any[]> {
    return this.http.get<any[]>(`${SESSION_API}/active/${carWashId}`);
  }

  /** Créer une session anonyme */
  createSession(carWashId: number, washTypeId: number, licensePlate: string, guestName: string): Observable<any> {
    return this.http.post<any>(`${SESSION_API}/anonymous`, {
      carWashId: carWashId.toString(), washTypeId: washTypeId.toString(), licensePlate, guestName
    });
  }

  /** Terminer une session */
  completeSession(sessionId: number): Observable<any> {
    return this.http.put<any>(`${SESSION_API}/${sessionId}/complete`, {});
  }

  /** Effectifs (shifts) */
  getShifts(carWashId: number): Observable<any[]> {
    return this.http.get<any[]>(`${SHIFT_API}/carwash/${carWashId}`);
  }

  /** Créer un shift */
  createShift(data: any): Observable<any> {
    return this.http.post<any>(SHIFT_API, data);
  }

  /** Supprimer un shift */
  deleteShift(shiftId: number): Observable<any> {
    return this.http.delete<any>(`${SHIFT_API}/${shiftId}`);
  }

  /** Réservations d'un lavage */
  getBookings(carWashId: number): Observable<any[]> {
    return this.http.get<any[]>(`${BOOKING_API}/carwash/${carWashId}`);
  }

  /** Mettre à jour statut réservation */
  updateBookingStatus(bookingId: number, status: string): Observable<any> {
    return this.http.put<any>(`${BOOKING_API}/${bookingId}/status`, { status });
  }

  /** Types de lavage */
  getWashTypes(carWashId: number): Observable<any[]> {
    return this.http.get<any[]>(`http://localhost:8080/api/carwashes/${carWashId}/washtypes`);
  }
}
