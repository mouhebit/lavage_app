import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Vehicle } from '../../_models/vehicle.model';

@Component({
  selector: 'app-vehicle-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './vehicle-card.component.html',
  styleUrls: []
})
export class VehicleCardComponent {
  @Input() vehicle!: Vehicle;
  @Output() edit = new EventEmitter<Vehicle>();
  @Output() delete = new EventEmitter<number>();
  @Output() setDefault = new EventEmitter<number>();

  getVehicleIcon(): string {
    return 'fas fa-car'; // could be dynamic based on brand later
  }
}
