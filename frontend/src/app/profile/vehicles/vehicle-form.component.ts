import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Vehicle } from '../../_models/vehicle.model';
import { UserService } from '../../_services/user.service';

@Component({
  selector: 'app-vehicle-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './vehicle-form.component.html',
  styleUrls: []
})
export class VehicleFormComponent implements OnInit {
  @Input() vehicle: Vehicle | null = null;
  @Output() close = new EventEmitter<void>();
  @Output() submit = new EventEmitter<void>();

  form: any = {
    licensePlate: '',
    brand: '',
    model: '',
    color: '',
    year: new Date().getFullYear()
  };

  loading = false;
  errorMessage = '';

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    if (this.vehicle) {
      this.form = { ...this.vehicle };
    }
  }

  onSubmit(): void {
    this.loading = true;
    this.errorMessage = '';

    const obs = this.vehicle 
      ? this.userService.updateVehicle(this.vehicle.id, this.form)
      : this.userService.addVehicle(this.form);

    obs.subscribe({
      next: () => {
        this.loading = false;
        this.submit.emit();
        this.close.emit();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Une erreur est survenue';
        this.loading = false;
      }
    });
  }
}
