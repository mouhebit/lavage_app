import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminProductService } from '../_services/admin-product.service';
import { Product } from '../_services/shop.service';
import { TokenStorageService } from '../_services/token-storage.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-product',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-product.component.html',
  styleUrls: ['./admin-product.component.css']
})
export class AdminProductComponent implements OnInit {
  products: Product[] = [];
  loading = true;
  searchTerm = '';
  
  showModal = false;
  isEditing = false;
  currentProduct: any = {
    name: '',
    description: '',
    price: 0,
    stockQuantity: 0,
    imageUrl: '',
    carWashId: null
  };

  constructor(
    private adminProductService: AdminProductService,
    private tokenStorage: TokenStorageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.tokenStorage.getUser();
    // In a real app, we'd get the admin's car wash ID. 
    // For now we assume carWashId 1 or get it from somewhere.
    this.currentProduct.carWashId = 1; 
    this.loadProducts();
  }

  loadProducts() {
    this.loading = true;
    this.adminProductService.getProductsByCarWash(this.currentProduct.carWashId).subscribe({
      next: (data) => {
        this.products = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  openAddModal() {
    this.isEditing = false;
    this.currentProduct = {
      name: '',
      description: '',
      price: 0,
      stockQuantity: 0,
      imageUrl: '',
      carWashId: 1
    };
    this.showModal = true;
  }

  openEditModal(product: Product) {
    this.isEditing = true;
    this.currentProduct = { ...product };
    this.showModal = true;
  }

  saveProduct() {
    if (this.isEditing) {
      this.adminProductService.updateProduct(this.currentProduct.id, this.currentProduct).subscribe(() => {
        this.loadProducts();
        this.showModal = false;
      });
    } else {
      this.adminProductService.addProduct(this.currentProduct).subscribe(() => {
        this.loadProducts();
        this.showModal = false;
      });
    }
  }

  deleteProduct(id: number) {
    if (confirm('Voulez-vous vraiment supprimer ce produit ?')) {
      this.adminProductService.deleteProduct(id).subscribe(() => {
        this.loadProducts();
      });
    }
  }

  get filteredProducts() {
    return this.products.filter(p => p.name.toLowerCase().includes(this.searchTerm.toLowerCase()));
  }

  logout() {
    this.tokenStorage.signOut();
    this.router.navigate(['/login']);
  }
}
