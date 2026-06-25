import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { GoogleMapsModule } from '@angular/google-maps';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import {
  SuperAdminService, SuperAdminCarWash, PlatformKpi,
  UserSummary, ActivityLog, MonthlyRevenuePoint
} from '../_services/super-admin.service';
import { TokenStorageService } from '../_services/token-storage.service';

@Component({
  selector: 'app-super-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, BaseChartDirective, GoogleMapsModule],
  templateUrl: './super-admin-dashboard.component.html'
})
export class SuperAdminDashboardComponent implements OnInit {
  activeTab: 'overview' | 'stations' | 'create' | 'users' | 'logs' = 'overview';

  kpis: PlatformKpi | null = null;
  carWashes: SuperAdminCarWash[] = [];
  users: UserSummary[] = [];
  logs: ActivityLog[] = [];

  isLoading = false;
  actionMsg = '';
  actionError = false;

  // Create form
  newCW = {
    name: '', street: '', city: 'Tunis', postalCode: '1000', latitude: 36.8065, longitude: 10.1815,
    adminUsername: '', adminEmail: '', adminFullName: '', adminPhone: '',
    adminPassword: '', planName: 'Premium Monthly', price: 49.99, durationMonths: 1
  };
  
  // Map for location picking
  mapCenter: google.maps.LatLngLiteral = { lat: 36.8065, lng: 10.1815 };
  mapZoom = 10;
  mapOptions: google.maps.MapOptions = {
    disableDefaultUI: false,
    mapTypeControl: false,
    streetViewControl: false,
    fullscreenControl: false
  };
  isCreating = false;

  // Overview view mode
  overviewViewMode: 'stations' | 'admins' = 'stations';

  // Detail Modals
  viewingAdmin: any = null;
  viewingStation: any = null;

  // Modals
  editingCW: SuperAdminCarWash | null = null;
  editForm = { name: '', street: '', city: '', postalCode: '' };
  editingSubCW: SuperAdminCarWash | null = null;
  subForm = { planName: '', price: 0, durationMonths: 0, status: '' };
  deletingId: number | null = null;

  // User filter
  userFilter: 'all' | 'admin' | 'user' = 'all';
  adminCityFilter: string = 'all';
  clientCarWashFilter: string = 'all';

  // ── Chart configs ─────────────────────────────────────────────────────────
  revenueChartData: ChartData<'bar'> = { labels: [], datasets: [] };
  revenueChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    plugins: {
      legend: { display: true, position: 'top', labels: { color: '#cbd5e1', font: { family: 'sans-serif', weight: 'bold' } } },
      tooltip: { mode: 'index', intersect: false }
    },
    scales: {
      y: { 
        beginAtZero: true, 
        grid: { color: 'rgba(255, 255, 255, 0.05)' }, 
        ticks: { color: '#94a3b8', callback: (v) => v + ' DT' } 
      },
      x: {
        grid: { color: 'rgba(255, 255, 255, 0.05)' },
        ticks: { color: '#94a3b8' }
      }
    }
  };

  sessionsChartData: ChartData<'line'> = { labels: [], datasets: [] };
  sessionsChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    plugins: { 
      legend: { display: false } 
    },
    scales: { 
      y: { 
        beginAtZero: true, 
        grid: { color: 'rgba(255, 255, 255, 0.05)' }, 
        ticks: { color: '#94a3b8' } 
      },
      x: {
        grid: { color: 'rgba(255, 255, 255, 0.05)' },
        ticks: { color: '#94a3b8' }
      }
    }
  };

  stationShareData: ChartData<'doughnut'> = { labels: [], datasets: [] };
  stationShareOptions: ChartConfiguration['options'] = {
    responsive: true,
    plugins: { 
      legend: { position: 'bottom', labels: { color: '#cbd5e1' } } 
    }
  };

  constructor(
    private svc: SuperAdminService,
    private tokenStorage: TokenStorageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadKpis();
    this.loadCarWashes();
  }

  setTab(tab: typeof this.activeTab): void {
    this.activeTab = tab;
    this.actionMsg = '';
    if (tab === 'stations') this.loadCarWashes();
    if (tab === 'users') this.loadUsers();
    if (tab === 'logs') this.loadLogs();
    if (tab === 'overview') this.loadKpis();
  }

  loadKpis(): void {
    this.svc.getPlatformKpis().subscribe({
      next: (data: PlatformKpi) => {
        this.kpis = data;
        this.buildCharts(data.monthlyRevenue, data.perStationKpis);
      },
      error: () => {}
    });
  }

  buildCharts(monthly: MonthlyRevenuePoint[], stations: any[]): void {
    const labels = monthly.map(m => m.month);
    const revenues = monthly.map(m => m.revenue);
    const sessions = monthly.map(m => m.sessions);

    this.revenueChartData = {
      labels,
      datasets: [
        {
          label: 'Chiffre d\'affaires (DT)',
          data: revenues,
          backgroundColor: 'rgba(99, 102, 241, 0.7)',
          borderColor: '#6366f1',
          borderWidth: 2,
          borderRadius: 6
        }
      ]
    };

    this.sessionsChartData = {
      labels,
      datasets: [
        {
          label: 'Sessions complétées',
          data: sessions,
          borderColor: '#a855f7',
          backgroundColor: 'rgba(168, 85, 247, 0.1)',
          tension: 0.4,
          fill: true,
          pointBackgroundColor: '#a855f7'
        }
      ]
    };

    // Doughnut: revenue share per station this month
    const activeStations = stations.filter(s => s.revenueMonth > 0);
    this.stationShareData = {
      labels: activeStations.map(s => s.name),
      datasets: [{
        data: activeStations.map(s => s.revenueMonth),
        backgroundColor: [
          '#6366f1', '#a855f7', '#ec4899', '#f43f5e', '#14b8a6',
          '#06b6d4', '#3b82f6', '#10b981', '#f59e0b', '#f97316'
        ]
      }]
    };
  }

  loadCarWashes(): void {
    this.isLoading = true;
    this.svc.getCarWashes().subscribe({
      next: (data: SuperAdminCarWash[]) => { this.carWashes = data; this.isLoading = false; },
      error: () => { this.isLoading = false; }
    });
  }

  loadUsers(): void {
    this.isLoading = true;
    this.svc.getAllUsers().subscribe({
      next: (data: UserSummary[]) => { this.users = data; this.isLoading = false; },
      error: () => { this.isLoading = false; }
    });
  }

  loadLogs(): void {
    this.isLoading = true;
    this.svc.getActivityLogs().subscribe({
      next: (data: ActivityLog[]) => { this.logs = data; this.isLoading = false; },
      error: () => { this.isLoading = false; }
    });
  }

  onMapClick(event: google.maps.MapMouseEvent): void {
    if (event.latLng) {
      this.newCW.latitude = event.latLng.lat();
      this.newCW.longitude = event.latLng.lng();
    }
  }

  onCityChange(): void {
    const cityCoords: Record<string, google.maps.LatLngLiteral> = {
      'Tunis': { lat: 36.8065, lng: 10.1815 },
      'Ariana': { lat: 36.8625, lng: 10.1956 },
      'Ben Arous': { lat: 36.7531, lng: 10.2222 },
      'Manouba': { lat: 36.8078, lng: 10.0864 },
      'Nabeul': { lat: 36.4561, lng: 10.7376 },
      'Sousse': { lat: 35.8256, lng: 10.6369 },
      'Monastir': { lat: 35.7767, lng: 10.8262 },
      'Sfax': { lat: 34.7406, lng: 10.7603 },
      'Bizerte': { lat: 37.2744, lng: 9.8739 }
    };
    if (cityCoords[this.newCW.city]) {
      this.mapCenter = cityCoords[this.newCW.city];
      this.newCW.latitude = this.mapCenter.lat;
      this.newCW.longitude = this.mapCenter.lng;
      this.mapZoom = 12;
    }
  }

  // ── Create ──────────────────────────────────────────────────────────────────
  onCreateCW(): void {
    this.isCreating = true;
    this.actionMsg = '';
    this.svc.createCarWash(this.newCW).subscribe({
      next: () => {
        this.actionMsg = '✅ Station créée ! Abonnement en attente (ONHOLD). Un email a été envoyé au gérant.';
        this.actionError = false;
        this.isCreating = false;
        this.resetCreateForm();
        this.loadCarWashes();
        this.loadKpis();
        setTimeout(() => this.setTab('stations'), 2500);
      },
      error: (err: any) => {
        this.actionMsg = err.error?.message || 'Erreur lors de la création.';
        this.actionError = true;
        this.isCreating = false;
      }
    });
  }

  resetCreateForm(): void {
    this.newCW = {
      name: '', street: '', city: 'Tunis', postalCode: '1000', latitude: 36.8065, longitude: 10.1815,
      adminUsername: '', adminEmail: '', adminFullName: '', adminPhone: '',
      adminPassword: '', planName: 'Premium Monthly', price: 49.99, durationMonths: 1
    };
  }

  // ── Edit ──────────────────────────────────────────────────────────────────
  openEdit(cw: SuperAdminCarWash): void {
    this.editingCW = cw;
    this.editForm = { name: cw.name, street: cw.street, city: cw.city, postalCode: cw.postalCode };
  }

  saveEdit(): void {
    if (!this.editingCW) return;
    this.svc.updateCarWash(this.editingCW.id, this.editForm).subscribe({
      next: () => { this.editingCW = null; this.loadCarWashes(); this.setMsg('✅ Station mise à jour.', false); },
      error: (e: any) => this.setMsg(e.error?.message || 'Erreur mise à jour.', true)
    });
  }

  // ── Suspend / Activate ────────────────────────────────────────────────────
  toggleStation(cw: SuperAdminCarWash): void {
    const isSuspended = cw.subscriptionStatus === 'SUSPENDED';
    const obs = isSuspended ? this.svc.activateCarWash(cw.id) : this.svc.suspendCarWash(cw.id);
    obs.subscribe({
      next: () => {
        this.loadCarWashes();
        this.loadKpis();
        this.setMsg(isSuspended ? '✅ Station activée.' : '⏸ Station suspendue.', false);
      },
      error: (e: any) => this.setMsg(e.error?.message || 'Erreur.', true)
    });
  }

  // ── Delete ────────────────────────────────────────────────────────────────
  confirmDelete(id: number): void { this.deletingId = id; }

  doDelete(): void {
    if (!this.deletingId) return;
    this.svc.deleteCarWash(this.deletingId).subscribe({
      next: () => {
        this.deletingId = null;
        this.loadCarWashes();
        this.loadKpis();
        this.setMsg('✅ Station supprimée.', false);
      },
      error: (e: any) => { this.deletingId = null; this.setMsg(e.error?.message || 'Erreur suppression.', true); }
    });
  }

  // ── Subscription modal ────────────────────────────────────────────────────
  openSubEdit(cw: SuperAdminCarWash): void {
    this.editingSubCW = cw;
    this.subForm = {
      planName: cw.planName,
      price: cw.subscriptionPrice || 0,
      durationMonths: 0,
      status: cw.subscriptionStatus
    };
  }

  saveSub(): void {
    if (!this.editingSubCW) return;
    const payload: any = {};
    if (this.subForm.planName) payload.planName = this.subForm.planName;
    if (this.subForm.price > 0) payload.price = this.subForm.price;
    if (this.subForm.durationMonths > 0) payload.durationMonths = this.subForm.durationMonths;
    if (this.subForm.status) payload.status = this.subForm.status;

    this.svc.updateSubscription(this.editingSubCW.id, payload).subscribe({
      next: () => {
        this.editingSubCW = null;
        this.loadCarWashes();
        this.loadKpis();
        this.setMsg('✅ Abonnement mis à jour.', false);
      },
      error: (e: any) => this.setMsg(e.error?.message || 'Erreur abo.', true)
    });
  }

  // ── Users ─────────────────────────────────────────────────────────────────
  get availableAdminCities(): string[] {
    const cities = new Set<string>();
    this.users.forEach(u => {
      if (u.roles.some(r => r.includes('ADMIN')) && u.associatedCities) {
        u.associatedCities.forEach(c => cities.add(c));
      }
    });
    return Array.from(cities).sort();
  }

  get availableClientCarWashes(): string[] {
    const cws = new Set<string>();
    this.users.forEach(u => {
      if (u.roles.every(r => !r.includes('ADMIN')) && u.associatedCarWashes) {
        u.associatedCarWashes.forEach(c => cws.add(c));
      }
    });
    return Array.from(cws).sort();
  }

  get filteredUsers(): UserSummary[] {
    const currentUser = this.tokenStorage.getUser();
    let result = this.users.filter(u => 
      u.id !== currentUser.id && 
      u.username !== currentUser.username && 
      !u.roles.includes('ROLE_SUPER_ADMIN')
    );
    
    if (this.userFilter === 'admin') {
      result = result.filter(u => u.roles.some(r => r.includes('ADMIN')));
      if (this.adminCityFilter !== 'all') {
        result = result.filter(u => u.associatedCities && u.associatedCities.includes(this.adminCityFilter));
      }
    } else if (this.userFilter === 'user') {
      result = result.filter(u => u.roles.every(r => !r.includes('ADMIN')));
      if (this.clientCarWashFilter !== 'all') {
        result = result.filter(u => u.associatedCarWashes && u.associatedCarWashes.includes(this.clientCarWashFilter));
      }
    }
    return result;
  }

  toggleUser(u: UserSummary): void {
    const obs = u.enabled ? this.svc.disableUser(u.id) : this.svc.enableUser(u.id);
    obs.subscribe({
      next: () => this.loadUsers(),
      error: (e: any) => this.setMsg(e.error?.message || 'Erreur.', true)
    });
  }

  // ── Helpers ───────────────────────────────────────────────────────────────
  setMsg(msg: string, isError: boolean): void {
    this.actionMsg = msg;
    this.actionError = isError;
    setTimeout(() => this.actionMsg = '', 4000);
  }

  statusClass(status: string): string {
    const map: Record<string, string> = {
      'ACTIVE': 'bg-emerald-100 text-emerald-700',
      'SUSPENDED': 'bg-orange-100 text-orange-700',
      'EXPIRED': 'bg-rose-100 text-rose-700',
      'ONHOLD': 'bg-amber-100 text-amber-700',
      'NO_SUBSCRIPTION': 'bg-slate-100 text-slate-500',
    };
    return map[status] || 'bg-slate-100 text-slate-500';
  }

  roleLabel(roles: string[]): string {
    if (roles.includes('ROLE_SUPER_ADMIN')) return 'Super Admin';
    if (roles.includes('ROLE_ADMIN_LAVAGE')) return 'Admin Lavage';
    return 'Client';
  }

  logLabel(action: string): { icon: string; color: string } {
    const map: Record<string, { icon: string; color: string }> = {
      CREATE_CARWASH:       { icon: '🏗️', color: 'text-blue-600' },
      UPDATE_CARWASH:       { icon: '✏️', color: 'text-amber-600' },
      DELETE_CARWASH:       { icon: '🗑️', color: 'text-rose-600' },
      SUSPEND_STATION:      { icon: '⏸️', color: 'text-orange-600' },
      ACTIVATE_STATION:     { icon: '▶️', color: 'text-emerald-600' },
      UPDATE_SUBSCRIPTION:  { icon: '💳', color: 'text-purple-600' },
      ENABLE_USER:          { icon: '✅', color: 'text-emerald-600' },
      DISABLE_USER:         { icon: '🚫', color: 'text-rose-600' },
    };
    return map[action] || { icon: '📋', color: 'text-slate-600' };
  }

  logout(): void {
    this.tokenStorage.signOut();
    this.router.navigate(['/login']);
  }
}
