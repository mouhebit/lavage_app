import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { TokenStorageService } from '../_services/token-storage.service';

@Component({
  selector: 'app-user-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <header class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl flex items-center justify-center overflow-hidden shadow-lg shadow-indigo-500/20">
            <img src="logo.png" alt="WashApp Logo" class="w-full h-full object-cover">
          </div>
          <span class="text-xl font-black text-white tracking-tight">Wash<span class="text-indigo-500">App</span></span>
        </div>
        <div class="flex items-center gap-6">
          <nav class="hidden md:flex gap-8 text-sm font-bold text-slate-400">
            <a routerLink="/home" routerLinkActive="text-white" [routerLinkActiveOptions]="{exact: true}" class="hover:text-white transition-colors">Accueil</a>
            <a routerLink="/shop" routerLinkActive="text-white" class="hover:text-white transition-colors">Boutique</a>
            <a routerLink="/loyalty" routerLinkActive="text-white" class="hover:text-white transition-colors">Fidélité</a>
            <a routerLink="/profile" routerLinkActive="text-white" class="hover:text-white transition-colors">Profil</a>
          </nav>
          <div class="flex items-center gap-3 border-l border-slate-800 pl-6 ml-2">
            <button routerLink="/profile" class="w-10 h-10 rounded-full bg-slate-800 border border-slate-700 flex items-center justify-center overflow-hidden hover:border-indigo-500 transition-all">
              <svg class="w-6 h-6 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path></svg>
            </button>
            <button (click)="logout()" class="w-10 h-10 rounded-full bg-slate-800 border border-slate-700 flex items-center justify-center hover:bg-rose-500/10 hover:border-rose-500/50 transition-all group" title="Déconnexion">
              <svg class="w-5 h-5 text-slate-400 group-hover:text-rose-400 transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path></svg>
            </button>
          </div>
        </div>
      </div>
    </header>
  `,
  styles: [`
    :host { display: block; }
  `]
})
export class UserNavbarComponent {
  constructor(private tokenStorage: TokenStorageService, private router: Router) {}

  logout(): void {
    this.tokenStorage.signOut();
    this.router.navigate(['/login']);
  }
}
