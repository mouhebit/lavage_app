import { Component, OnInit } from '@angular/core';
import { ShopService, Product } from '../_services/shop.service';
import { CartService } from '../_services/cart.service';
import { CommonModule } from '@angular/common';
import { TokenStorageService } from '../_services/token-storage.service';
import { Router } from '@angular/router';
import { UserNavbarComponent } from '../navbar/user-navbar.component';

import { CartSidebarComponent } from '../cart-sidebar/cart-sidebar.component';

@Component({
  selector: 'app-shop',
  standalone: true,
  imports: [CommonModule, UserNavbarComponent, CartSidebarComponent],
  templateUrl: './shop.component.html',
  styleUrl: './shop.component.css'
})
export class ShopComponent implements OnInit {
  products: Product[] = [];
  filteredProducts: Product[] = [];
  loading = true;

  constructor(private shopService: ShopService, private cartService: CartService, private tokenStorageService: TokenStorageService, private router: Router) {}

  ngOnInit(): void {
    const simulatedCarWashId = 1; // Temporaire, à relier au contexte de l'application
    this.shopService.getProductsByCarWash(simulatedCarWashId).subscribe({
      next: (data) => {
        // En attendant le vrai backend, on met des produits bidons si c'est vide pour pouvoir tester l'UI !
        if(data && data.length > 0) {
           this.products = data;
        } else {
           this.products = [
             { id: 1, name: 'Cire Brillance Ultime', description: 'Cire de protection longue durée avec finition miroir', price: 25.5, stockQuantity: 10, imageUrl: '/assets/shop/product_cire.png' },
             { id: 2, name: 'Désodorisant Voiture', description: 'Parfum frais longue durée pour habitacle', price: 5.0, stockQuantity: 50, imageUrl: '/assets/shop/product_desodorisant.png' },
             { id: 3, name: 'Chiffon Microfibre Pro', description: 'Absorption max sans rayure (lot de 3)', price: 12.0, stockQuantity: 20, imageUrl: '/assets/shop/product_chiffon.png' },
             { id: 4, name: 'Nettoyant Jantes Actif', description: 'Formule sans acide pour jantes éclatantes', price: 18.0, stockQuantity: 15, imageUrl: '/assets/shop/product_jantes.png' },
             { id: 5, name: 'Nettoyant Vitres Anti-Buée', description: 'Transparence parfaite et protection', price: 9.5, stockQuantity: 30, imageUrl: '/assets/shop/product_vitres.png' },
             { id: 6, name: 'Shampooing Mousse Active', description: 'Mousse dense pour lavage carrosserie', price: 22.0, stockQuantity: 0, imageUrl: '/assets/shop/product_shampooing.png' },
             { id: 7, name: 'Rénovateur Plastiques', description: 'Redonne l\'aspect neuf aux plastiques intérieurs', price: 14.5, stockQuantity: 25, imageUrl: '/assets/shop/product_renovateur.png' },
             { id: 8, name: 'Kit Polissage Phares', description: 'Restauration complète de la clarté', price: 19.9, stockQuantity: 5, imageUrl: '/assets/shop/product_phares.png' }
           ];
        }
        this.filteredProducts = [...this.products];
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  addToCart(product: Product) {
    if (product.stockQuantity > 0) {
      this.cartService.addToCart(product);
    }
  }

  filter(category: string) {
    if (category === 'all') {
      this.filteredProducts = [...this.products];
    } else if (category === 'entretien') {
      const entretienKeywords = ['cire', 'nettoyant', 'shampooing', 'dégraissant', 'rénovateur'];
      this.filteredProducts = this.products.filter(p => entretienKeywords.some(k => p.name.toLowerCase().includes(k) || p.description.toLowerCase().includes(k)));
    } else if (category === 'accessoire') {
      const accessoireKeywords = ['désodorisant', 'chiffon', 'parfum'];
      this.filteredProducts = this.products.filter(p => accessoireKeywords.some(k => p.name.toLowerCase().includes(k) || p.description.toLowerCase().includes(k)));
    }
  }

  logout(): void {
    this.tokenStorageService.signOut();
    this.router.navigate(['/login']);
  }
}
