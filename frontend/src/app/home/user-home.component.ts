import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GoogleMapsModule } from '@angular/google-maps';
import { UserDashboardService, CarWashAvailability } from '../_services/user-dashboard.service';
import { TokenStorageService } from '../_services/token-storage.service';
import { Router, RouterModule } from '@angular/router';
import { UserNavbarComponent } from '../navbar/user-navbar.component';
import { BookingService } from '../_services/booking.service';
import { RealtimeTrackingService } from '../_services/realtime-tracking.service';

@Component({
  selector: 'app-user-home',
  standalone: true,
  imports: [CommonModule, GoogleMapsModule, RouterModule, UserNavbarComponent],
  templateUrl: './user-home.component.html',
  styleUrls: ['./user-home.component.css']
})
export class UserHomeComponent implements OnInit, OnDestroy {
  userLocation: google.maps.LatLngLiteral | null = null;
  center: google.maps.LatLngLiteral = { lat: 36.8065, lng: 10.1815 };
  zoom = 12;
  
  showLocationPrompt = true;
  isLoading = true;
  
  stats = {
    totalCarWashes: 0,
    availableNow: 0
  };
  
  carWashes: CarWashAvailability[] = [];
  nearestCarWash: CarWashAvailability | null = null;

  activeSessions: any[] = [];
  myBookings: any[] = [];
  showQrModal = false;
  selectedBookingForQr: any = null;

  mapOptions: google.maps.MapOptions = {
    disableDefaultUI: true,
    zoomControl: true,
    styles: [
      { "elementType": "geometry", "stylers": [{ "color": "#1f2937" }] },
      { "elementType": "labels.text.fill", "stylers": [{ "color": "#9ca3af" }] },
      { "featureType": "water", "elementType": "geometry", "stylers": [{ "color": "#111827" }] }
    ]
  };

  constructor(
    private dashboardService: UserDashboardService,
    private storageService: TokenStorageService,
    private router: Router,
    private bookingService: BookingService,
    private trackingService: RealtimeTrackingService
  ) {}

  ngOnInit(): void {
    if (this.storageService.getUserLocation()) {
      this.userLocation = this.storageService.getUserLocation();
      this.showLocationPrompt = false;
      this.initDashboard();
    }
    
    this.dashboardService.getStats().subscribe(data => this.stats = data);
    this.loadActiveSessions();
    this.loadBookings();
  }

  ngOnDestroy(): void {
    this.trackingService.disconnect();
  }

  requestLocation() {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          this.userLocation = {
            lat: position.coords.latitude,
            lng: position.coords.longitude
          };
          this.storageService.saveUserLocation(this.userLocation);
          this.showLocationPrompt = false;
          this.initDashboard();
        },
        (error) => {
          console.error('Location denied', error);
          this.showLocationPrompt = false;
          this.initDashboard(); // Proceed with default location
        }
      );
    } else {
      this.showLocationPrompt = false;
      this.initDashboard();
    }
  }

  initDashboard() {
    this.isLoading = true;
    this.dashboardService.getAvailability().subscribe({
      next: (data) => {
        this.carWashes = data;
        if (this.userLocation) {
          this.calculateDistances();
          this.nearestCarWash = [...this.carWashes].sort((a, b) => (a.distance || 0) - (b.distance || 0))[0];
          this.center = this.userLocation;
        }
        this.isLoading = false;
      },
      error: (err) => {
        console.error(err);
        this.isLoading = false;
      }
    });
  }

  calculateDistances() {
    if (!this.userLocation) return;
    this.carWashes.forEach(cw => {
      cw.distance = this.getDistance(
        this.userLocation!.lat, this.userLocation!.lng,
        cw.latitude, cw.longitude
      );
    });
  }

  getDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
    const R = 6371; // Earth radius in km
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
              Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
              Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return R * c;
  }

  getMarkerIcon(status: string): string {
    const baseUrl = 'https://maps.google.com/mapfiles/ms/icons/';
    if (status === 'LOW') return baseUrl + 'green-dot.png';
    if (status === 'MEDIUM') return baseUrl + 'blue-dot.png';
    if (status === 'HIGH') return baseUrl + 'orange-dot.png';
    return baseUrl + 'red-dot.png';
  }

  onMarkerClick(cw: CarWashAvailability) {
    this.router.navigate(['/carwash', cw.id, 'book']);
  }

  loadActiveSessions() {
    this.dashboardService.getActiveSessions().subscribe({
      next: (data) => {
        this.activeSessions = data;
        if (data && data.length > 0) {
          const session = data[0];
          this.trackingService.connect(session.id);
          this.trackingService.getStatusUpdates().subscribe((update) => {
            if (update && update.status) {
              session.status = update.status;
              if (update.status === 'COMPLETED') {
                this.activeSessions = [];
                this.trackingService.disconnect();
              }
            }
          });
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadBookings() {
    this.bookingService.getUserBookings().subscribe({
      next: (data) => {
        this.myBookings = data.filter(b => b.status === 'PENDING' || b.status === 'CONFIRMED');
      },
      error: (err) => console.error(err)
    });
  }

  cancelBooking(bookingId: number) {
    if (confirm('Voulez-vous vraiment annuler cette réservation ?')) {
      this.bookingService.cancelBooking(bookingId).subscribe({
        next: () => {
          this.loadBookings();
        },
        error: (err) => console.error(err)
      });
    }
  }

  openQrModal(booking: any) {
    this.selectedBookingForQr = booking;
    this.showQrModal = true;
  }

  closeQrModal() {
    this.selectedBookingForQr = null;
    this.showQrModal = false;
  }

  confirmPickup(sessionId: number) {
    this.dashboardService.confirmPickup(sessionId).subscribe({
      next: () => {
        this.activeSessions = [];
        this.trackingService.disconnect();
      },
      error: (err) => console.error(err)
    });
  }

  getTimelineProgress(status: string): number {
    switch (status) {
      case 'WAITING': return 20;
      case 'IN_PROGRESS': return 50;
      case 'DRYING': return 75;
      case 'READY': return 100;
      default: return 0;
    }
  }

  logout() {
    this.storageService.signOut();
    this.router.navigate(['/login']);
  }
}
