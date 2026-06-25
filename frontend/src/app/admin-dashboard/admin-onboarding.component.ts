import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminOnboardingService } from '../_services/admin-onboarding.service';

@Component({
  selector: 'app-admin-onboarding',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div *ngIf="visible" class="fixed inset-0 z-[200] flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-md">
      <div class="bg-white rounded-[2.5rem] shadow-2xl w-full max-w-4xl overflow-hidden animate-zoom-in">
        
        <!-- Sidebar / Progress -->
        <div class="flex h-[600px]">
          <div class="w-1/3 bg-slate-900 p-10 text-white flex flex-col justify-between">
            <div>
              <div class="flex items-center gap-3 mb-10">
                <div class="w-8 h-8 rounded-lg flex items-center justify-center overflow-hidden">
                  <img src="logo.png" alt="WashApp Logo" class="w-full h-full object-cover">
                </div>
                <span class="text-lg font-black tracking-tight">Configuration</span>
              </div>
              
              <div class="space-y-8">
                <div *ngFor="let s of steps; let i = index" class="flex items-center gap-4 group">
                  <div [class]="i + 1 <= step ? 'bg-indigo-500 text-white' : 'bg-slate-800 text-slate-500'" class="w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold transition-all">
                    <span *ngIf="i + 1 < step">✓</span>
                    <span *ngIf="i + 1 >= step">{{ i + 1 }}</span>
                  </div>
                  <div class="flex flex-col">
                    <span [class]="i + 1 === step ? 'text-white' : 'text-slate-500'" class="text-sm font-bold transition-colors">{{ s.title }}</span>
                    <span class="text-[10px] text-slate-600 font-bold uppercase tracking-widest">{{ s.subtitle }}</span>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="bg-indigo-500/10 p-4 rounded-2xl border border-indigo-500/20">
              <p class="text-xs text-indigo-300 font-medium leading-relaxed">
                Configurez votre station pour commencer à recevoir des clients. Une fois terminé, votre station passera en mode <b>ACTIVE</b>.
              </p>
            </div>
          </div>

          <!-- Main Content -->
          <div class="flex-1 bg-slate-50 flex flex-col">
            <div class="flex-1 p-12 overflow-y-auto">
              
              <!-- Step 1: Select Station -->
              <div *ngIf="step === 1" class="space-y-6 animate-fade-in">
                <h2 class="text-3xl font-black text-slate-900">Bienvenue ! 👋</h2>
                <p class="text-slate-500 font-medium">Choisissez la station que vous souhaitez configurer aujourd'hui.</p>
                <div class="grid grid-cols-1 gap-4 pt-4">
                  <button *ngFor="let s of stations" (click)="selectStation(s)" 
                    class="p-6 text-left rounded-3xl border-2 transition-all group flex justify-between items-center"
                    [class]="selectedStation?.id === s.id ? 'border-indigo-600 bg-indigo-50' : 'border-slate-200 bg-white hover:border-slate-300'">
                    <div>
                      <h3 class="font-black text-slate-900 group-hover:text-indigo-600">{{ s.name }}</h3>
                      <span class="text-xs font-bold text-slate-400 uppercase tracking-widest">{{ s.status }}</span>
                    </div>
                    <div *ngIf="selectedStation?.id === s.id" class="w-6 h-6 bg-indigo-600 rounded-full flex items-center justify-center text-white">✓</div>
                  </button>
                </div>
              </div>

              <!-- Step 2: Capacity & Hours -->
              <div *ngIf="step === 2" class="space-y-8 animate-fade-in">
                <h2 class="text-3xl font-black text-slate-900">Horaires d'Ouverture</h2>
                <div class="grid grid-cols-2 gap-6">
                  <div>
                    <label class="block text-xs font-black text-slate-400 uppercase tracking-widest mb-2">Ouverture</label>
                    <input type="time" [(ngModel)]="config.openingTime" class="w-full px-6 py-4 rounded-2xl border-2 border-slate-200 focus:border-indigo-500 outline-none font-black text-slate-900">
                  </div>
                  <div>
                    <label class="block text-xs font-black text-slate-400 uppercase tracking-widest mb-2">Fermeture</label>
                    <input type="time" [(ngModel)]="config.closingTime" class="w-full px-6 py-4 rounded-2xl border-2 border-slate-200 focus:border-indigo-500 outline-none font-black text-slate-900">
                  </div>
                </div>
              </div>

              <!-- Step 3: Staff -->
              <div *ngIf="step === 3" class="space-y-6 animate-fade-in">
                <h2 class="text-3xl font-black text-slate-900">Capacité Quotidienne</h2>
                <p class="text-slate-500 font-medium">Nombre de voitures simultanées pouvant être lavées par jour.</p>
                <div class="grid grid-cols-1 gap-3 pt-2">
                  <div *ngFor="let day of days" class="flex items-center justify-between p-4 bg-white rounded-2xl border border-slate-200">
                    <span class="font-bold text-slate-700">{{ day }}</span>
                    <div class="flex items-center gap-4">
                      <button (click)="changeStaff(day, -1)" class="w-8 h-8 rounded-lg bg-slate-100 hover:bg-slate-200 flex items-center justify-center font-bold text-slate-600">-</button>
                      <span class="w-8 text-center font-black text-indigo-600">{{ config.staffPerDay[day] }}</span>
                      <button (click)="changeStaff(day, 1)" class="w-8 h-8 rounded-lg bg-slate-100 hover:bg-slate-200 flex items-center justify-center font-bold text-slate-600">+</button>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Step 4: Wash Types -->
              <div *ngIf="step === 4" class="space-y-6 animate-fade-in">
                <div class="flex justify-between items-center">
                  <h2 class="text-3xl font-black text-slate-900">Types de Lavage</h2>
                  <div class="flex gap-4">
                    <button (click)="addWashType()" class="text-indigo-600 font-bold text-sm">+ Ajouter</button>
                  </div>
                </div>
                <div class="space-y-4 pt-2">
                  <div *ngFor="let wt of config.washTypes; let i = index" class="p-6 bg-white rounded-3xl border border-slate-200 space-y-4">
                    <div class="flex gap-4">
                      <input placeholder="Nom (ex: Complet)" [(ngModel)]="wt.name" class="flex-1 px-4 py-2 rounded-xl border border-slate-200 font-black text-slate-900 text-sm placeholder-slate-400">
                      <input type="number" placeholder="Prix (DT)" [(ngModel)]="wt.price" class="w-24 px-4 py-2 rounded-xl border border-slate-200 font-black text-slate-900 text-sm placeholder-slate-400">
                    </div>
                    <div class="flex gap-4">
                      <input placeholder="Durée (min)" type="number" [(ngModel)]="wt.estimatedDuration" class="w-32 px-4 py-2 rounded-xl border border-slate-200 font-black text-slate-900 text-sm placeholder-slate-400">
                      <input placeholder="Description" [(ngModel)]="wt.description" class="flex-1 px-4 py-2 rounded-xl border border-slate-200 text-sm font-bold text-slate-900 placeholder-slate-400">
                      <button (click)="removeWashType(i)" class="text-rose-500 p-2">🗑️</button>
                    </div>
                  </div>
                </div>
              </div>

            </div>

            <!-- Footer Navigation -->
            <div class="p-8 bg-white border-t border-slate-100 flex justify-between items-center">
              <button *ngIf="step > 1" (click)="step = step - 1" class="px-8 py-4 text-slate-500 font-bold hover:text-slate-900 transition-colors">Retour</button>
              <button *ngIf="step === 1 && stations.length > 1 && selectedStation" (click)="selectedStation = null" class="px-8 py-4 text-slate-500 font-bold hover:text-slate-900 transition-colors">Changer de station</button>
              <div *ngIf="step === 1 && (!selectedStation || stations.length <= 1)"></div>
              
              <button *ngIf="step < 4" (click)="nextStep()" [disabled]="step === 1 && !selectedStation"
                class="px-10 py-4 bg-slate-900 text-white rounded-2xl font-black shadow-xl shadow-slate-200 hover:bg-slate-800 transition-all disabled:opacity-50">
                Suivant →
              </button>
              <button *ngIf="step === 4" (click)="finish()" [disabled]="isSubmitting"
                class="px-10 py-4 bg-indigo-600 text-white rounded-2xl font-black shadow-xl shadow-indigo-200 hover:bg-indigo-500 transition-all flex items-center gap-2">
                {{ isSubmitting ? 'Activation...' : 'Terminer & Activer ✨' }}
              </button>
            </div>
          </div>
        </div>

      </div>
    </div>
  `,
  styles: [`
    @keyframes zoom-in {
      from { opacity: 0; transform: scale(0.95); }
      to { opacity: 1; transform: scale(1); }
    }
    @keyframes fade-in {
      from { opacity: 0; transform: translateY(10px); }
      to { opacity: 1; transform: translateY(0); }
    }
    .animate-zoom-in { animation: zoom-in 0.3s ease-out forwards; }
    .animate-fade-in { animation: fade-in 0.4s ease-out forwards; }
  `]
})
export class AdminOnboardingComponent implements OnInit {
  @Output() completed = new EventEmitter<void>();

  visible = false;
  step = 1;
  stations: any[] = [];
  selectedStation: any = null;
  isSubmitting = false;

  days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];
  steps = [
    { title: 'Station', subtitle: 'Sélection' },
    { title: 'Horaires', subtitle: 'Ouverture' },
    { title: 'Capacité', subtitle: 'Voitures Simultanées' },
    { title: 'Services', subtitle: 'Types de lavage' }
  ];

  config: any = {
    capacity: 2,
    openingTime: '08:00',
    closingTime: '19:00',
    staffPerDay: {},
    washTypes: [
      { name: 'Lavage Simple', description: 'Extérieur uniquement', price: 10, estimatedDuration: 20 },
      { name: 'Lavage Complet', description: 'Intérieur & Extérieur', price: 20, estimatedDuration: 40 }
    ]
  };

  constructor(private onboardingService: AdminOnboardingService) {
    this.days.forEach(d => this.config.staffPerDay[d] = 2);
  }

  ngOnInit(): void {
    this.checkOnboarding();
  }

  checkOnboarding(): void {
    this.onboardingService.getStationsToConfigure().subscribe(data => {
      if (data && data.length > 0) {
        this.stations = data;
        this.visible = true;
      }
    });
  }

  selectStation(s: any): void {
    this.selectedStation = s;
  }

  nextStep(): void {
    if (this.step < 4) this.step++;
  }

  changeStaff(day: string, delta: number): void {
    const val = this.config.staffPerDay[day] + delta;
    if (val >= 1) this.config.staffPerDay[day] = val;
  }

  addWashType(): void {
    this.config.washTypes.push({ name: '', description: '', price: 0, estimatedDuration: 30 });
  }

  removeWashType(index: number): void {
    this.config.washTypes.splice(index, 1);
  }

  finish(): void {
    if (!this.selectedStation) return;
    
    // Validation
    if (!this.config.openingTime || !this.config.closingTime) {
      alert('Veuillez renseigner les horaires.');
      return;
    }
    if (this.config.washTypes.some((wt: any) => !wt.name || wt.price < 0)) {
      alert('Veuillez remplir correctement les types de lavage (Nom obligatoire).');
      return;
    }

    this.isSubmitting = true;
    this.onboardingService.configureStation(this.selectedStation.id, this.config).subscribe({
      next: () => {
        this.isSubmitting = false;
        // Check if more stations need config
        this.stations = this.stations.filter(s => s.id !== this.selectedStation.id);
        if (this.stations.length > 0) {
          this.step = 1;
          this.selectedStation = null;
          // Reset config for next station
          this.config = {
            capacity: 2,
            openingTime: '08:00',
            closingTime: '19:00',
            staffPerDay: {},
            washTypes: [
              { name: 'Lavage Simple', description: 'Extérieur uniquement', price: 10, estimatedDuration: 20 },
              { name: 'Lavage Complet', description: 'Intérieur & Extérieur', price: 20, estimatedDuration: 40 }
            ]
          };
          this.days.forEach(d => this.config.staffPerDay[d] = 2);
        } else {
          this.visible = false;
          this.completed.emit();
        }
      },
      error: (err: any) => { 
        this.isSubmitting = false; 
        const msg = err.error?.message || err.error || 'Erreur lors de la configuration.';
        alert(msg); 
      }
    });
  }
}
