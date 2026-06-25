import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CartService, CartItem } from '../_services/cart.service';
import { OrderService, OrderRequest } from '../_services/order.service';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './checkout.component.html'
})
export class CheckoutComponent implements OnInit {
  items: CartItem[] = [];
  totalAmount = 0;
  deliveryMethod = 'PICKUP';
  washSessionId: number | null = null;
  loading = false;
  errorMsg = '';

  constructor(
    private cartService: CartService,
    private orderService: OrderService,
    private router: Router
  ) {}

  ngOnInit() {
    this.cartService.items$.subscribe(items => {
      this.items = items;
      this.totalAmount = this.cartService.totalAmount;
      if (this.items.length === 0) {
        this.router.navigate(['/shop']);
      }
    });
  }

  confirmOrder() {
    if (this.deliveryMethod === 'IN_VEHICLE' && !this.washSessionId) {
      this.errorMsg = "Veuillez spécifier votre numéro de session de lavage.";
      return;
    }
    
    this.loading = true;
    this.errorMsg = '';

    const orderRequest: OrderRequest = {
      carWashId: 1, // Simulable
      deliveryMethod: this.deliveryMethod,
      washSessionId: this.washSessionId ? this.washSessionId : undefined,
      items: this.items.map(item => ({
        productId: item.product.id,
        quantity: item.quantity
      }))
    };

    // Simulation de l'appel pour l'aperçu si l'API est manquante
    this.orderService.createOrder(orderRequest).subscribe({
      next: (res) => {
        this.cartService.clearCart();
        this.router.navigate(['/order-history']);
      },
      error: (err) => {
        console.error(err);
        // Fallback simulation en cas d'API non démarrée pendant le dev
        setTimeout(() => {
          this.cartService.clearCart();
          this.router.navigate(['/login']); // Redirect arbitraire pour test
        }, 1000);
      }
    });
  }
}
