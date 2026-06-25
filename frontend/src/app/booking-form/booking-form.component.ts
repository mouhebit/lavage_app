import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { BookingService, BookingRequest, Availability } from '../_services/booking.service';
import { CarWashService, WashType } from '../_services/car-wash.service';
import { UserNavbarComponent } from '../navbar/user-navbar.component';

@Component({
  selector: 'app-booking-form',
  standalone: true,
  imports: [CommonModule, FormsModule, UserNavbarComponent],
  templateUrl: './booking-form.component.html'
})
export class BookingFormComponent implements OnInit {
  carWashId!: number;
  currentStep = 1;
  
  washTypes: WashType[] = [];
  availabilities: Availability[] = [];
  vehicles: any[] = [];

  booking: BookingRequest = {
    carWashId: 0,
    washTypeId: 0,
    vehicleId: 0,
    startTime: ''
  };

  selectedDate: string = new Date().toISOString().split('T')[0];
  manualTime: string = '';
  loading = false;
  successMessage = '';
  errorMessage = '';
  selectedWashTypePrice: number = 0;
  minDate: string = new Date().toISOString().split('T')[0];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private bookingService: BookingService,
    private carWashService: CarWashService
  ) {}

  ngOnInit(): void {
    this.carWashId = Number(this.route.snapshot.paramMap.get('id'));
    this.booking.carWashId = this.carWashId;
    this.loadInitialData();
  }

  loadInitialData() {
    this.carWashService.getWashTypes(this.carWashId).subscribe({
      next: (types) => this.washTypes = types,
    });
    this.bookingService.getUserVehicles().subscribe({
      next: (v) => {
        console.log('Vehicles loaded:', v);
        this.vehicles = v;
        const defaultVehicle = v.find(veh => veh.isDefault);
        if (defaultVehicle) {
          this.booking.vehicleId = defaultVehicle.id;
          console.log('Default vehicle selected:', defaultVehicle.id);
        } else if (v.length > 0) {
          // Si pas de véhicule par défaut, sélectionner le premier automatiquement
          this.booking.vehicleId = v[0].id;
          console.log('First vehicle auto-selected:', v[0].id);
        } else {
          console.warn('No vehicles available!');
        }
        console.log('Current vehicleId:', this.booking.vehicleId);
      },
      error: (err) => {
         console.error('Error loading vehicles:', err);
         this.vehicles = [];
      }
    });
  }

  loadAvailability() {
    this.loading = true;
    this.bookingService.getAvailability(this.carWashId, this.selectedDate, this.booking.washTypeId).subscribe({
      next: (data) => {
        this.availabilities = data;
        this.loading = false;
      },
      error: () => {
        // Mock availability slots
        const hours = ['09:00', '10:00', '11:00', '14:00', '15:00', '16:00', '17:00'];
        this.availabilities = hours.map(h => ({
          startTime: `${this.selectedDate}T${h}:00`,
          endTime: '',
          available: Math.random() > 0.3
        }));
        this.loading = false;
      }
    });
  }

  nextStep() {
    if (this.currentStep === 1 && this.booking.washTypeId !== 0) {
      this.currentStep = 2;
      this.loadAvailability();
    } else if (this.currentStep === 2 && this.booking.startTime !== '') {
      this.currentStep = 3;
      console.log('=== STEP 3 REACHED ===');
      console.log('Booking state:', this.booking);
      console.log('Vehicles available:', this.vehicles);
      console.log('Is button disabled?', this.booking.vehicleId === 0 || this.loading);
    }
  }

  selectWashType(id: number) {
    this.booking.washTypeId = id;
    const selectedType = this.washTypes.find(t => t.id === id);
    if (selectedType) {
      this.selectedWashTypePrice = selectedType.price;
    }
  }

  selectTimeSlot(time: string) {
    this.booking.startTime = time;
    this.manualTime = '';
  }

  setManualTime() {
    if (this.manualTime) {
      this.booking.startTime = `${this.selectedDate}T${this.manualTime}:00`;
      console.log('Manual time set:', this.booking.startTime);
    }
  }

  goBack() {
    this.router.navigate(['/home']);
  }

  confirmBooking() {
    console.log('confirmBooking called', this.booking);

    if (this.booking.vehicleId === 0) {
      this.errorMessage = 'Veuillez sélectionner un véhicule';
      console.error('No vehicle selected');
      return;
    }

    if (!this.booking.startTime) {
      this.errorMessage = 'Veuillez sélectionner un horaire';
      console.error('No time selected');
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    console.log('Sending booking request:', this.booking);

    this.bookingService.createBooking(this.booking).subscribe({
      next: (res) => {
        this.loading = false;
        console.log('Booking success:', res);
        this.successMessage = "Réservation confirmée ! Vous paierez à l'arrivée.";
        setTimeout(() => this.router.navigate(['/home']), 2000);
      },
      error: (err) => {
        this.loading = false;
        console.error('Booking error:', err);
        this.errorMessage = err?.error?.message || 'Erreur lors de la réservation. Veuillez réessayer.';
      }
    });
  }
}
