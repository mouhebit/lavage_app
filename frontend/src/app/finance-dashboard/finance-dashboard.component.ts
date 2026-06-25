import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminFinanceService, Expense } from '../_services/admin-finance.service';
import { forkJoin } from 'rxjs';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData, ChartType } from 'chart.js';
import { AuthService } from '../_services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-finance-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, BaseChartDirective],
  templateUrl: './finance-dashboard.component.html'
})
export class FinanceDashboardComponent implements OnInit {
  dailyReport: any = { totalRevenue: 0, totalCommission: 0, netProfit: 0 };
  monthlyReport: any = { totalRevenue: 0, totalExpenses: 0, netProfit: 0 };
  expenses: Expense[] = [];
  
  selectedDate: string = new Date().toISOString().split('T')[0];
  showExpenseModal = false;
  loading: boolean = false;
  
  newExpense: Expense = {
    category: 'SALARIÉS',
    amount: 0,
    description: '',
    date: new Date().toISOString().split('T')[0]
  };

  categories = ['SALARIÉS', 'ÉLECTRICITÉ', 'EAU', 'LOYER', 'PRODUITS', 'MAINTENANCE', 'AUTRE'];
  carWashId = 1; // ID statique pour le moment

  // Charts
  evolutionData: ChartData<'line'> = { labels: [], datasets: [] };
  repartitionData: ChartData<'doughnut'> = { labels: [], datasets: [] };
  peakHoursData: ChartData<'bar'> = { labels: [], datasets: [] };

  chartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: true, position: 'bottom', labels: { color: '#94a3b8' } }
    }
  };

  lineChartOptions: ChartConfiguration['options'] = {
    ...this.chartOptions,
    scales: {
      y: { grid: { color: '#334155' }, ticks: { color: '#94a3b8' } },
      x: { grid: { display: false }, ticks: { color: '#94a3b8' } }
    }
  };

  barChartOptions: ChartConfiguration['options'] = {
    ...this.chartOptions,
    scales: {
      y: { beginAtZero: true, grid: { color: '#334155' }, ticks: { color: '#94a3b8', stepSize: 1 } },
      x: { grid: { display: false }, ticks: { color: '#94a3b8' } }
    }
  };

  constructor(
    private financeService: AdminFinanceService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData() {
    this.loading = true;
    const dateObj = new Date(this.selectedDate);
    const year = dateObj.getFullYear();
    const month = dateObj.getMonth() + 1;

    forkJoin({
      daily: this.financeService.getDailyRevenue(this.carWashId, this.selectedDate),
      monthly: this.financeService.getMonthlyRevenue(this.carWashId, year, month),
      expenses: this.financeService.getExpenses(),
      kpis: this.financeService.getTodayKpis(this.carWashId),
      evolution: this.financeService.getRevenueEvolution(this.carWashId),
      repartition: this.financeService.getRepartition(this.carWashId),
      peak: this.financeService.getPeakHours(this.carWashId)
    }).subscribe({
      next: (results) => {
        this.dailyReport = results.daily;
        this.monthlyReport = results.monthly;
        this.expenses = results.expenses;
        
        // Populate KPIs from dashboard API
        this.dailyReport.totalRevenue = results.kpis.revenueToday;
        this.dailyReport.processed = results.kpis.processed;
        this.dailyReport.inProgress = results.kpis.inProgress;
        this.dailyReport.occupancyRate = results.kpis.occupancyRate;
        this.dailyReport.totalCommission = results.kpis.revenueToday * 0.1;
        this.dailyReport.netRevenue = results.kpis.revenueToday * 0.9;

        // Evolution Chart
        this.evolutionData = {
          labels: results.evolution.labels,
          datasets: [{
            data: results.evolution.data,
            label: 'Chiffre d\'Affaires (TND)',
            borderColor: '#10b981',
            backgroundColor: 'rgba(16, 185, 129, 0.1)',
            fill: true,
            tension: 0.4
          }]
        };

        // Repartition Chart
        this.repartitionData = {
          labels: results.repartition.labels,
          datasets: [{
            data: results.repartition.data,
            backgroundColor: ['#10b981', '#6366f1', '#f59e0b', '#ef4444', '#8b5cf6'],
            borderWidth: 0
          }]
        };

        // Peak Hours Chart
        this.peakHoursData = {
          labels: results.peak.labels,
          datasets: [{
            data: results.peak.data,
            label: 'Véhicules',
            backgroundColor: '#6366f1',
            borderRadius: 8
          }]
        };

        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  submitExpense() {
    if (!this.newExpense.amount || !this.newExpense.description) return;
    this.financeService.addExpense(this.newExpense).subscribe({
      next: () => {
        this.loadData();
        this.showExpenseModal = false;
      },
      error: () => {
        // Mock success
        this.expenses.unshift({...this.newExpense, id: Date.now()});
        this.showExpenseModal = false;
      }
    });
  }

  exportPDF() {
    alert("Génération du PDF en cours... (Simulé)");
  }

  exportExcel() {
    alert("Génération de l'Excel en cours... (Simulé)");
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
