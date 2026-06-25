import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService } from '../_services/user.service';
import { UserProfile } from '../_models/user.model';

@Component({
  selector: 'app-profile-edit',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile-edit.component.html',
  styleUrls: []
})
export class ProfileEditComponent {
  @Input() user: UserProfile | null = null;
  @Output() profileUpdated = new EventEmitter<void>();

  form: any = {
    fullName: '',
    phone: '',
    avatarUrl: ''
  };
  
  isSuccessful = false;
  errorMessage = '';
  loading = false;

  constructor(private userService: UserService) {}

  ngOnChanges(): void {
    if (this.user) {
      this.form.fullName = this.user.fullName;
      this.form.phone = this.user.phone;
      this.form.avatarUrl = this.user.avatarUrl;
    }
  }

  onSubmit(): void {
    this.loading = true;
    this.userService.updateProfile(this.form).subscribe({
      next: (data) => {
        this.isSuccessful = true;
        this.loading = false;
        this.profileUpdated.emit();
        setTimeout(() => this.isSuccessful = false, 3000);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Une erreur est survenue';
        this.loading = false;
      }
    });
  }
}
