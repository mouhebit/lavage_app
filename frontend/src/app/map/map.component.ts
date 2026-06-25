import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GoogleMapsModule } from '@angular/google-maps';
import { CarWashService, CarWash } from '../_services/car-wash.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-map',
  standalone: true,
  imports: [CommonModule, GoogleMapsModule],
  templateUrl: './map.component.html'
})
export class MapComponent implements OnInit {
  center: google.maps.LatLngLiteral = { lat: 36.8065, lng: 10.1815 };
  zoom = 12;
  
  carWashes: CarWash[] = [];
  
  options: google.maps.MapOptions = {
    mapId: '98d5c4b4a1a3a2', // Mock ID
    disableDefaultUI: true,
    zoomControl: true,
    scrollwheel: true,
    disableDoubleClickZoom: true,
    maxZoom: 18,
    minZoom: 8,
    styles: [
      {
        "elementType": "geometry",
        "stylers": [{ "color": "#1f2937" }]
      },
      {
        "elementType": "labels.text.fill",
        "stylers": [{ "color": "#9ca3af" }]
      }
    ]
  };

  constructor(
    private carWashService: CarWashService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.getUserLocation();
    this.loadCarWashes();
  }

  getUserLocation() {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition((position) => {
        this.center = {
          lat: position.coords.latitude,
          lng: position.coords.longitude,
        };
      });
    }
  }

  loadCarWashes() {
    this.carWashService.getAll().subscribe({
      next: (data) => {
        this.carWashes = data;
      },
      error: () => {
        // Fallback Mocks
        this.carWashes = [
          { id: 1, name: 'Tunis Central Wash', address: 'Av. Habib Bourguiba', latitude: 36.8065, longitude: 10.1815, occupancy: 'LOW' },
          { id: 2, name: 'La Marsa Premium', address: 'Corniche La Marsa', latitude: 36.8322, longitude: 10.2378, occupancy: 'MEDIUM' },
          { id: 3, name: 'Ariana Express', address: 'Route de la Soukra', latitude: 36.8510, longitude: 10.2010, occupancy: 'HIGH' }
        ];
      }
    });
  }

  getMarkerIcon(occupancy: string): string {
    // Note: Pour une vraie app, on utiliserait des URLs d'assets réels.
    // Ici on simule avec des couleurs via des marqueurs par défaut ou SVG data URI.
    const baseUrl = 'https://maps.google.com/mapfiles/ms/icons/';
    if (occupancy === 'LOW') return baseUrl + 'green-dot.png';
    if (occupancy === 'MEDIUM') return baseUrl + 'orange-dot.png';
    return baseUrl + 'red-dot.png';
  }

  onMarkerClick(carWash: CarWash) {
    this.router.navigate(['/carwash', carWash.id]);
  }
}
