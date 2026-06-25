import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API = 'http://localhost:8080/api/superadmin';

export interface SuperAdminCarWash {
  id: number;
  name: string;
  street: string;
  city: string;
  postalCode: string;
  adminUsername: string;
  adminEmail: string;
  subscriptionStatus: string;
  subscriptionEndDate: string | null;
  subscriptionStartDate: string | null;
  planName: string;
  subscriptionPrice: number;
}

export interface CarWashKpiItem {
  id: number;
  name: string;
  adminUsername: string;
  revenueToday: number;
  revenueMonth: number;
  sessionsToday: number;
  subscriptionStatus: string;
  subscriptionPlan: string;
  subscriptionEndDate: string;
  subscriptionPrice: number;
}

export interface MonthlyRevenuePoint {
  month: string;
  revenue: number;
  sessions: number;
}

export interface AdminSubscriptionKpiItem {
  adminId: number;
  adminUsername: string;
  adminEmail: string;
  adminFullName: string;
  numberOfStations: number;
  totalRevenueToday: number;
  totalRevenueMonth: number;
  subscriptionStatus: string;
  subscriptionPlan: string;
  subscriptionEndDate: string;
  subscriptionPrice: number;
}

export interface PlatformKpi {
  reportDate: string;
  totalCarWashes: number;
  activeSubscriptions: number;
  onholdSubscriptions: number;
  expiringSoonSubscriptions: number;
  expiredSubscriptions: number;
  suspendedStations: number;
  totalUsers: number;
  totalPlatformRevenueToday: number;
  totalPlatformRevenueMonth: number;
  totalSubscriptionRevenue: number;
  perStationKpis: CarWashKpiItem[];
  perAdminKpis: AdminSubscriptionKpiItem[];
  monthlyRevenue: MonthlyRevenuePoint[];
}

export interface UserSummary {
  id: number;
  username: string;
  email: string;
  fullName: string;
  phone: string;
  roles: string[];
  enabled: boolean;
  loyaltyPoints: number;
  associatedCities: string[];
  associatedCarWashes: string[];
}

export interface ActivityLog {
  id: number;
  action: string;
  targetType: string;
  targetId: number;
  details: string;
  performedAt: string;
  performedBy: string;
}

@Injectable({ providedIn: 'root' })
export class SuperAdminService {
  constructor(private http: HttpClient) {}

  getPlatformKpis(): Observable<PlatformKpi> {
    return this.http.get<PlatformKpi>(`${API}/kpis`);
  }

  getCarWashes(): Observable<SuperAdminCarWash[]> {
    return this.http.get<SuperAdminCarWash[]>(`${API}/carwashes`);
  }

  createCarWash(data: any): Observable<any> {
    return this.http.post(`${API}/carwashes`, data);
  }

  updateCarWash(id: number, data: any): Observable<any> {
    return this.http.put(`${API}/carwashes/${id}`, data);
  }

  suspendCarWash(id: number): Observable<any> {
    return this.http.patch(`${API}/carwashes/${id}/suspend`, {});
  }

  activateCarWash(id: number): Observable<any> {
    return this.http.patch(`${API}/carwashes/${id}/activate`, {});
  }

  deleteCarWash(id: number): Observable<any> {
    return this.http.delete(`${API}/carwashes/${id}`);
  }

  updateSubscription(carWashId: number, data: any): Observable<any> {
    return this.http.put(`${API}/carwashes/${carWashId}/subscription`, data);
  }

  getAllUsers(): Observable<UserSummary[]> {
    return this.http.get<UserSummary[]>(`${API}/users`);
  }

  enableUser(id: number): Observable<any> {
    return this.http.patch(`${API}/users/${id}/enable`, {});
  }

  disableUser(id: number): Observable<any> {
    return this.http.patch(`${API}/users/${id}/disable`, {});
  }

  getActivityLogs(): Observable<ActivityLog[]> {
    return this.http.get<ActivityLog[]>(`${API}/logs`);
  }
}
