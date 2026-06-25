import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { Product } from './shop.service';

export interface CartItem {
  product: Product;
  quantity: number;
}

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private itemsSubject = new BehaviorSubject<CartItem[]>(this.loadCart());
  public items$ = this.itemsSubject.asObservable();

  constructor() { }

  private loadCart(): CartItem[] {
    const saved = localStorage.getItem('cart');
    return saved ? JSON.parse(saved) : [];
  }

  private saveCart(items: CartItem[]) {
    localStorage.setItem('cart', JSON.stringify(items));
    this.itemsSubject.next(items);
  }

  addToCart(product: Product) {
    const currentItems = this.itemsSubject.value;
    const existing = currentItems.find(i => i.product.id === product.id);
    
    if (existing) {
      if (existing.quantity < product.stockQuantity) {
        existing.quantity += 1;
      }
    } else {
      currentItems.push({ product, quantity: 1 });
    }
    this.saveCart([...currentItems]);
  }

  decreaseQuantity(productId: number) {
    let currentItems = this.itemsSubject.value;
    const existing = currentItems.find(i => i.product.id === productId);
    if (existing) {
      existing.quantity -= 1;
      if (existing.quantity <= 0) {
        currentItems = currentItems.filter(i => i.product.id !== productId);
      }
      this.saveCart([...currentItems]);
    }
  }

  removeItem(productId: number) {
    const currentItems = this.itemsSubject.value.filter(i => i.product.id !== productId);
    this.saveCart(currentItems);
  }

  clearCart() {
    this.saveCart([]);
  }

  get totalAmount(): number {
    return this.itemsSubject.value.reduce((acc, item) => acc + (item.product.price * item.quantity), 0);
  }

  getCartItems(): CartItem[] {
    return this.itemsSubject.value;
  }
}
