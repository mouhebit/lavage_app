import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { VehicleCardComponent } from './vehicle-card.component';
import { VehicleFormComponent } from './vehicle-form.component';
import { UserService } from '../../_services/user.service';
import { Vehicle } from '../../_models/vehicle.model';

@Component({
  selector: 'app-vehicles-list',
  standalone: true,
  imports: [CommonModule, VehicleCardComponent, VehicleFormComponent],
  templateUrl: './vehicles-list.component.html',
  styleUrls: []
})
export class VehiclesListComponent implements OnInit {
  vehicles: Vehicle[] = [];
  loading: boolean = true;
  showForm: boolean = false;
  editingVehicle: Vehicle | null = null;

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.loadVehicles();
  }

  loadVehicles(): void {
    this.loading = true;
    this.userService.getVehicles().subscribe({
      next: (data) => {
        this.vehicles = data;
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  onAddVehicle(): void {
    this.editingVehicle = null;
    this.showForm = true;
  }

  onEditVehicle(vehicle: Vehicle): void {
    this.editingVehicle = vehicle;
    this.showForm = true;
  }

  onFormClose(): void {
    this.showForm = false;
    this.editingVehicle = null;
  }

  onFormSubmit(): void {
    this.showForm = false;
    this.editingVehicle = null;
    this.loadVehicles();
  }

  onDeleteVehicle(id: number): void {
    if (confirm('Voulez-vous vraiment supprimer ce véhicule ?')) {
      this.userService.deleteVehicle(id).subscribe({
        next: () => this.loadVehicles(),
        error: (err) => alert(err.error?.message || 'Erreur lors de la suppression')
      });
    }
  }

  onSetDefault(id: number): void {
    this.userService.setDefaultVehicle(id).subscribe({
      next: () => this.loadVehicles(),
      error: (err) => alert(err.error?.message || 'Erreur lors de la modification')
    });
  }
}
