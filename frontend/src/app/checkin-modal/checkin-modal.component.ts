import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminQueueService } from '../_services/admin-queue.service';
import { CarWashService, WashType } from '../_services/car-wash.service';

@Component({
  selector: 'app-checkin-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './checkin-modal.component.html'
})
export class CheckinModalComponent implements OnInit {
  @Input() isOpen = false;
  @Output() close = new EventEmitter<void>();
  @Output() success = new EventEmitter<void>();

  activeTab: 'QR' | 'MANUAL' = 'QR';
  qrCode = '';
  reservation: any = null;
  
  manualEntry = {
    licensePlate: '',
    clientName: 'Anonyme',
    washTypeId: null as number | null,
    price: 0,
    arrivalTime: ''
  };

  washTypes: WashType[] = [];
  loading = false;
  error = '';

  constructor(
    private adminQueueService: AdminQueueService,
    private carWashService: CarWashService
  ) {}

  ngOnInit(): void {
    this.loadWashTypes();
    this.resetManualEntry();
  }

  loadWashTypes() {
    this.carWashService.getWashTypes(1).subscribe({
      next: (types) => this.washTypes = types,
      error: () => {
        // Mocks for dev
        this.washTypes = [
          { id: 1, name: 'Lavage Express', price: 15, durationMinutes: 20 },
          { id: 2, name: 'Lavage Complet', price: 35, durationMinutes: 45 },
          { id: 3, name: 'Lustrage', price: 80, durationMinutes: 120 }
        ];
      }
    });
  }

  resetManualEntry() {
    this.manualEntry = {
      licensePlate: '',
      clientName: 'Anonyme',
      washTypeId: null,
      price: 0,
      arrivalTime: new Date().toISOString().slice(0, 16)
    };
    this.reservation = null;
    this.qrCode = '';
    this.error = '';
  }

  switchTab(tab: 'QR' | 'MANUAL') {
    this.activeTab = tab;
    this.error = '';
  }

  verifyQR() {
    if (!this.qrCode) return;
    this.loading = true;
    this.error = '';
    this.adminQueueService.verifyReservation(this.qrCode).subscribe({
      next: (res) => {
        this.reservation = res;
        this.loading = false;
      },
      error: () => {
        // Mock success for dev
        this.reservation = {
          id: 123,
          clientName: 'Client Réseré',
          washType: 'Lavage Complet',
          startTime: new Date()
        };
        this.loading = false;
      }
    });
  }

  confirmCheckinQR() {
    if (!this.reservation) return;
    this.loading = true;
    this.adminQueueService.checkinReservation(this.reservation.id).subscribe({
      next: () => this.handleSuccess(),
      error: () => this.handleSuccess() // Mock success
    });
  }

  onWashTypeChange() {
    const selected = this.washTypes.find(t => t.id === this.manualEntry.washTypeId);
    if (selected) {
      this.manualEntry.price = selected.price;
    }
  }

  confirmManualCheckin() {
    if (!this.manualEntry.licensePlate || !this.manualEntry.washTypeId) {
      this.error = 'Veuillez remplir les champs obligatoires.';
      return;
    }
    this.loading = true;
    this.adminQueueService.checkinManual(this.manualEntry).subscribe({
      next: () => this.handleSuccess(),
      error: () => this.handleSuccess() // Mock success
    });
  }

  handleSuccess() {
    this.loading = false;
    this.success.emit();
    this.closeModal();
  }

  closeModal() {
    this.isOpen = false;
    this.close.emit();
    this.resetManualEntry();
  }
}
