import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CartService, CartItem } from '../_services/cart.service';

@Component({
  selector: 'app-cart-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <!-- Floating Button -->
    <button (click)="toggleSidebar()" class="fixed bottom-8 right-8 z-40 bg-slate-900 text-white p-4 rounded-full shadow-2xl hover:scale-110 transition-transform duration-300 flex items-center justify-center">
      <div class="relative">
        <svg class="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path></svg>
        <span *ngIf="items.length > 0" class="absolute -top-3 -right-3 bg-indigo-600 text-white text-xs font-bold w-6 h-6 rounded-full flex items-center justify-center animate-bounce">{{ items.length }}</span>
      </div>
    </button>

    <!-- Overlay -->
    <div *ngIf="isOpen" (click)="toggleSidebar()" class="fixed inset-0 bg-slate-900 bg-opacity-30 z-40 backdrop-blur-sm transition-opacity"></div>

    <!-- Sidebar -->
    <div [ngClass]="isOpen ? 'translate-x-0' : 'translate-x-full'" class="fixed top-0 right-0 h-full w-full sm:w-[400px] bg-white shadow-2xl z-50 transition-transform duration-300 ease-in-out flex flex-col">
      <!-- Header -->
      <div class="px-6 py-5 border-b border-slate-100 flex items-center justify-between bg-slate-50">
        <h2 class="text-xl font-bold text-slate-900 flex items-center gap-2">
          <svg class="w-6 h-6 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"></path></svg>
          Votre Panier
        </h2>
        <button (click)="toggleSidebar()" class="p-2 text-slate-400 hover:bg-slate-200 hover:text-slate-700 rounded-full transition"><svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg></button>
      </div>

      <!-- Items Section -->
      <div class="flex-1 overflow-y-auto p-6 space-y-6">
        <div *ngIf="items.length === 0" class="h-full flex flex-col items-center justify-center text-center space-y-4">
          <div class="p-6 bg-slate-50 rounded-full">
            <svg class="w-16 h-16 text-slate-300" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path></svg>
          </div>
          <p class="text-lg text-slate-500">Votre panier est vide</p>
          <button (click)="toggleSidebar()" routerLink="/shop" class="text-indigo-600 font-medium hover:text-indigo-800">Parcourir la boutique</button>
        </div>

        <!-- Item Card -->
        <div *ngFor="let item of items" class="flex gap-4 p-4 rounded-xl border border-slate-100 bg-white hover:border-indigo-100 transition shadow-sm">
          <div class="w-20 h-20 bg-slate-50 rounded-lg flex-shrink-0 flex items-center justify-center text-slate-400">
             <svg class="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg>
          </div>
          <div class="flex-1 flex flex-col justify-between">
            <div class="flex justify-between items-start">
              <div>
                <h3 class="font-bold text-slate-900 text-sm">{{ item.product.name }}</h3>
                <p class="text-xs text-slate-500 mt-1">{{ item.product.price }} TND</p>
              </div>
              <button (click)="removeItem(item.product.id)" class="text-red-400 hover:bg-red-50 hover:text-red-600 p-1 rounded transition"><svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path></svg></button>
            </div>
            
            <div class="flex items-center gap-3 bg-slate-50 w-max rounded-lg px-2 py-1 mt-2">
              <button (click)="decrease(item)" class="text-slate-500 hover:text-slate-900 p-1"><svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 12H4"></path></svg></button>
              <span class="text-slate-900 font-medium text-sm w-4 text-center">{{ item.quantity }}</span>
              <button (click)="increase(item)" class="text-slate-500 hover:text-slate-900 p-1"><svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path></svg></button>
            </div>
          </div>
        </div>
      </div>

      <!-- Footer/Checkout -->
      <div *ngIf="items.length > 0" class="border-t border-slate-100 p-6 bg-slate-50">
        <div class="flex items-center justify-between mb-4">
          <span class="text-slate-500">Sous-total</span>
          <span class="text-2xl font-black text-slate-900">{{ cartService.totalAmount }} TND</span>
        </div>
        <button (click)="toggleSidebar()" routerLink="/checkout" class="w-full bg-indigo-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-indigo-200 hover:bg-indigo-700 hover:scale-[1.02] transition-all flex items-center justify-center gap-2">
          <span>Valider la commande</span>
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 8l4 4m0 0l-4 4m4-4H3"></path></svg>
        </button>
      </div>
    </div>
  `
})
export class CartSidebarComponent implements OnInit {
  isOpen = false;
  items: CartItem[] = [];

  constructor(public cartService: CartService) {}

  ngOnInit() {
    this.cartService.items$.subscribe(items => this.items = items);
  }

  toggleSidebar() {
    this.isOpen = !this.isOpen;
  }

  increase(item: CartItem) {
    this.cartService.addToCart(item.product);
  }

  decrease(item: CartItem) {
    this.cartService.decreaseQuantity(item.product.id);
  }

  removeItem(productId: number) {
    this.cartService.removeItem(productId);
  }
}
