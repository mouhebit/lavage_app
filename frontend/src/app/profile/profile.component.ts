import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ProfileEditComponent } from './profile-edit.component';
import { PasswordChangeComponent } from './password-change.component';
import { VehiclesListComponent } from './vehicles/vehicles-list.component';
import { UserService } from '../_services/user.service';
import { UserProfile } from '../_models/user.model';
import { UserNavbarComponent } from '../navbar/user-navbar.component';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, ProfileEditComponent, PasswordChangeComponent, VehiclesListComponent, UserNavbarComponent],
  templateUrl: './profile.component.html',
  styleUrls: []
})
export class ProfileComponent implements OnInit {
  activeTab: string = 'profile';
  user: UserProfile | null = null;
  loading: boolean = true;

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.loading = true;
    this.userService.getUserProfile().subscribe({
      next: (data) => {
        this.user = data;
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  setActiveTab(tab: string): void {
    this.activeTab = tab;
  }
}
