import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import { forkJoin, interval, Subscription } from 'rxjs';
import { AdminDashboardService } from '../_services/admin-dashboard.service';
import { TokenStorageService } from '../_services/token-storage.service';
import { AdminOnboardingComponent } from './admin-onboarding.component';

type Tab = 'overview' | 'queue' | 'sessions' | 'finance' | 'bookings' | 'shifts';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, BaseChartDirective, AdminOnboardingComponent],
  templateUrl: './admin-dashboard.component.html'
})
export class AdminDashboardComponent implements OnInit, OnDestroy {
  activeTab: Tab = 'overview';

  // ── Lavages de l'admin ────────────────────────────────────────────────────
  myCarWashes: any[] = [];
  selectedCarWash: any = null;
  loadingCW = true;

  // ── Overview KPIs ─────────────────────────────────────────────────────────
  kpis: any = { revenueToday: 0, vehiclesProcessed: 0, inProgress: 0, occupancyRate: 0 };
  loadingKpis = true;

  // ── Charts ────────────────────────────────────────────────────────────────
  lineChartData: ChartConfiguration['data'] = {
    datasets: [{ data: [], label: 'CA (DT)', backgroundColor: 'rgba(99,102,241,0.18)', borderColor: '#6366f1', pointBackgroundColor: '#6366f1', fill: 'origin', tension: 0.4, borderWidth: 2 }],
    labels: []
  };
  lineChartOptions: ChartConfiguration['options'] = {
    responsive: true, maintainAspectRatio: false,
    scales: { y: { ticks: { callback: (v) => v + ' DT' } } }
  };
  pieChartData: ChartData<'doughnut'> = { labels: [], datasets: [{ data: [], backgroundColor: ['#6366f1','#10b981','#f59e0b','#ef4444','#8b5cf6','#ec4899','#06b6d4'] }] };
  pieChartOptions: ChartConfiguration['options'] = { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'right' } } };
  barChartData: ChartData<'bar'> = { labels: [], datasets: [{ data: [], label: 'Véhicules', backgroundColor: '#6366f1', borderRadius: 6 }] };
  barChartOptions: ChartConfiguration['options'] = { responsive: true, maintainAspectRatio: false };

  // ── Queue (file en temps réel) ────────────────────────────────────────────
  activeSessions: any[] = [];
  loadingQueue = false;
  washTypes: any[] = [];
  newSession = { washTypeId: '', licensePlate: '', guestName: '' };
  isCreatingSession = false;
  private queueInterval?: Subscription;

  // ── Sessions (historique) ─────────────────────────────────────────────────
  sessionHistory: any[] = [];
  loadingSessions = false;
  sessionFilters = {
    mode: 'day' as 'day' | 'range' | 'hourRange',
    date: new Date().toISOString().split('T')[0],
    dateFrom: new Date().toISOString().split('T')[0],
    dateTo: new Date().toISOString().split('T')[0],
    hourFrom: 8,
    hourTo: 20
  };

  // ── Finance ───────────────────────────────────────────────────────────────
  financeMode: 'day' | 'month' = 'day';
  financeDate = new Date().toISOString().split('T')[0];
  financeYear = new Date().getFullYear();
  financeMonth = new Date().getMonth() + 1;
  financeData: any = null;
  loadingFinance = false;
  newExpense = { category: 'PRODUCT', amount: 0, description: '', date: new Date().toISOString().split('T')[0] };
  expenseCategories = ['PRODUCT', 'EQUIPMENT', 'SALARY', 'UTILITY', 'MAINTENANCE', 'OTHER'];
  showExpenseForm = false;

  // ── Réservations ──────────────────────────────────────────────────────────
  bookings: any[] = [];
  loadingBookings = false;
  bookingFilter = 'all';

  // ── Shifts (Effectif) ─────────────────────────────────────────────────────
  shifts: any[] = [];
  loadingShifts = false;
  newShift = { name: '', startTime: '08:00', endTime: '16:00', capacity: 2 };
  showShiftForm = false;

  // ── Flash message ─────────────────────────────────────────────────────────
  msg = '';
  msgError = false;

  constructor(
    private svc: AdminDashboardService,
    private tokenStorage: TokenStorageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCarWashes();
  }

  ngOnDestroy(): void {
    this.queueInterval?.unsubscribe();
  }

  // ── Car wash selection ────────────────────────────────────────────────────
  loadCarWashes(): void {
    this.loadingCW = true;
    this.svc.getMyCarWashes().subscribe({
      next: (data) => {
        this.myCarWashes = data;
        if (data.length > 0) {
          this.selectedCarWash = data[0];
          this.loadTabData();
        }
        this.loadingCW = false;
      },
      error: () => { this.loadingCW = false; }
    });
  }

  selectCarWash(cw: any): void {
    this.selectedCarWash = cw;
    this.loadTabData();
  }

  get cwId(): number { return this.selectedCarWash?.id ?? 0; }

  loadTabData(): void {
    if (!this.cwId) return;
    this.loadOverview();
    if (this.activeTab === 'queue') this.loadQueue();
    if (this.activeTab === 'sessions') this.loadSessions();
    if (this.activeTab === 'finance') this.loadFinance();
    if (this.activeTab === 'bookings') this.loadBookings();
    if (this.activeTab === 'shifts') this.loadShifts();
  }

  setTab(tab: Tab): void {
    this.activeTab = tab;
    this.msg = '';
    if (!this.cwId) return;
    if (tab === 'overview') this.loadOverview();
    if (tab === 'queue') this.loadQueue();
    if (tab === 'sessions') this.loadSessions();
    if (tab === 'finance') this.loadFinance();
    if (tab === 'bookings') this.loadBookings();
    if (tab === 'shifts') this.loadShifts();
  }

  // ── Overview ──────────────────────────────────────────────────────────────
  loadOverview(): void {
    this.loadingKpis = true;
    forkJoin({
      kpis: this.svc.getTodayStats(this.cwId),
      evolution: this.svc.getRevenueEvolution(this.cwId),
      repartition: this.svc.getWashTypeRepartition(this.cwId),
      peak: this.svc.getPeakHours(this.cwId)
    }).subscribe({
      next: (res) => {
        this.kpis = res.kpis;
        this.lineChartData = { ...this.lineChartData, labels: res.evolution.labels, datasets: [{ ...this.lineChartData.datasets[0], data: res.evolution.data }] };
        this.pieChartData = { labels: res.repartition.labels, datasets: [{ ...this.pieChartData.datasets[0], data: res.repartition.data }] };
        this.barChartData = { labels: res.peak.labels, datasets: [{ ...this.barChartData.datasets[0], data: res.peak.data }] };
        this.loadingKpis = false;
      },
      error: () => { this.loadingKpis = false; }
    });
  }

  // ── Queue ─────────────────────────────────────────────────────────────────
  loadQueue(): void {
    this.loadingQueue = true;
    forkJoin({
      sessions: this.svc.getActiveSessions(this.cwId),
      types: this.svc.getWashTypes(this.cwId)
    }).subscribe({
      next: (res) => { this.activeSessions = res.sessions; this.washTypes = res.types; this.loadingQueue = false; },
      error: () => { this.loadingQueue = false; }
    });
    // Auto-refresh toutes les 30s
    this.queueInterval?.unsubscribe();
    this.queueInterval = interval(30000).subscribe(() => {
      if (this.activeTab === 'queue') this.svc.getActiveSessions(this.cwId).subscribe(d => this.activeSessions = d);
    });
  }

  createSession(): void {
    if (!this.newSession.washTypeId) return;
    this.isCreatingSession = true;
    this.svc.createSession(this.cwId, +this.newSession.washTypeId, this.newSession.licensePlate, this.newSession.guestName).subscribe({
      next: () => {
        this.isCreatingSession = false;
        this.newSession = { washTypeId: '', licensePlate: '', guestName: '' };
        this.loadQueue();
        this.setMsg('✅ Véhicule enregistré en file.', false);
      },
      error: (e) => { this.isCreatingSession = false; this.setMsg(e.error?.message || 'Erreur.', true); }
    });
  }

  completeSession(id: number): void {
    this.svc.completeSession(id).subscribe({
      next: () => { this.loadQueue(); this.loadOverview(); this.setMsg('✅ Lavage terminé.', false); },
      error: () => this.setMsg('Erreur.', true)
    });
  }

  // ── Sessions (historique) ─────────────────────────────────────────────────
  loadSessions(): void {
    this.loadingSessions = true;
    const f = this.sessionFilters;
    let params: any = {};
    if (f.mode === 'day') params.date = f.date;
    if (f.mode === 'range') { params.dateFrom = f.dateFrom; params.dateTo = f.dateTo; }
    if (f.mode === 'hourRange') { params.date = f.date; params.hourFrom = f.hourFrom; params.hourTo = f.hourTo; }
    this.svc.getSessions(this.cwId, params).subscribe({
      next: (d) => { this.sessionHistory = d; this.loadingSessions = false; },
      error: () => { this.loadingSessions = false; }
    });
  }

  statusBadge(s: string): string {
    const m: Record<string, string> = { IN_PROGRESS: 'bg-blue-100 text-blue-700', COMPLETED: 'bg-emerald-100 text-emerald-700', WAITING: 'bg-amber-100 text-amber-700', DRYING: 'bg-purple-100 text-purple-700' };
    return m[s] || 'bg-slate-100 text-slate-600';
  }

  get sessionStats() {
    const total = this.sessionHistory.length;
    const completed = this.sessionHistory.filter(s => s.status === 'COMPLETED').length;
    const revenue = this.sessionHistory.filter(s => s.status === 'COMPLETED').reduce((sum, s) => sum + (s.price || 0), 0);
    return { total, completed, revenue };
  }

  // ── Finance ───────────────────────────────────────────────────────────────
  loadFinance(): void {
    this.loadingFinance = true;
    const obs = this.financeMode === 'day'
      ? this.svc.getDailyFinance(this.cwId, this.financeDate)
      : this.svc.getMonthlyFinance(this.cwId, this.financeYear, this.financeMonth);
    obs.subscribe({
      next: (d) => { this.financeData = d; this.loadingFinance = false; },
      error: () => { this.loadingFinance = false; }
    });
  }

  submitExpense(): void {
    this.svc.addExpense(this.cwId, this.newExpense.category, this.newExpense.amount, this.newExpense.description, this.newExpense.date).subscribe({
      next: () => {
        this.showExpenseForm = false;
        this.newExpense = { category: 'PRODUCT', amount: 0, description: '', date: new Date().toISOString().split('T')[0] };
        this.loadFinance();
        this.setMsg('✅ Dépense ajoutée.', false);
      },
      error: () => this.setMsg('Erreur ajout dépense.', true)
    });
  }

  get months() {
    return ['Janvier','Février','Mars','Avril','Mai','Juin','Juillet','Août','Septembre','Octobre','Novembre','Décembre'];
  }

  // ── Réservations ──────────────────────────────────────────────────────────
  loadBookings(): void {
    this.loadingBookings = true;
    this.svc.getBookings(this.cwId).subscribe({
      next: (d) => { this.bookings = d; this.loadingBookings = false; },
      error: () => { this.loadingBookings = false; }
    });
  }

  get filteredBookings() {
    if (this.bookingFilter === 'all') return this.bookings;
    return this.bookings.filter(b => b.status === this.bookingFilter);
  }

  updateBooking(id: number, status: string): void {
    this.svc.updateBookingStatus(id, status).subscribe({
      next: () => { this.loadBookings(); this.setMsg('✅ Réservation mise à jour.', false); },
      error: () => this.setMsg('Erreur mise à jour.', true)
    });
  }

  bookingBadge(s: string): string {
    const m: Record<string, string> = { PENDING: 'bg-amber-100 text-amber-700', CONFIRMED: 'bg-blue-100 text-blue-700', COMPLETED: 'bg-emerald-100 text-emerald-700', CANCELLED: 'bg-rose-100 text-rose-700' };
    return m[s] || 'bg-slate-100 text-slate-600';
  }

  // ── Shifts ────────────────────────────────────────────────────────────────
  loadShifts(): void {
    this.loadingShifts = true;
    this.svc.getShifts(this.cwId).subscribe({
      next: (d) => { this.shifts = d; this.loadingShifts = false; },
      error: () => { this.loadingShifts = false; }
    });
  }

  addShift(): void {
    this.svc.createShift({ ...this.newShift, carWashId: this.cwId }).subscribe({
      next: () => {
        this.showShiftForm = false;
        this.newShift = { name: '', startTime: '08:00', endTime: '16:00', capacity: 2 };
        this.loadShifts();
        this.setMsg('✅ Créneau ajouté.', false);
      },
      error: (e) => this.setMsg(e.error?.message || 'Erreur.', true)
    });
  }

  deleteShift(id: number): void {
    this.svc.deleteShift(id).subscribe({
      next: () => { this.loadShifts(); this.setMsg('✅ Créneau supprimé.', false); },
      error: () => this.setMsg('Erreur suppression.', true)
    });
  }

  get totalCapacity() { return this.shifts.reduce((s, sh) => s + (sh.capacity || 0), 0); }

  // ── Helpers ───────────────────────────────────────────────────────────────
  setMsg(text: string, isError: boolean): void {
    this.msg = text; this.msgError = isError;
    setTimeout(() => this.msg = '', 4000);
  }

  logout(): void {
    this.tokenStorage.signOut();
    this.router.navigate(['/login']);
  }
}
