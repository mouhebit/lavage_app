import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService } from '../_services/user.service';

@Component({
  selector: 'app-password-change',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './password-change.component.html',
  styleUrls: []
})
export class PasswordChangeComponent {
  form: any = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  };
  
  isSuccessful = false;
  errorMessage = '';
  loading = false;

  constructor(private userService: UserService) {}

  onSubmit(): void {
    if (this.form.newPassword !== this.form.confirmPassword) {
      this.errorMessage = 'Les mots de passe ne correspondent pas.';
      return;
    }

    this.loading = true;
    this.userService.changePassword({
      oldPassword: this.form.oldPassword,
      newPassword: this.form.newPassword
    }).subscribe({
      next: (data) => {
        this.isSuccessful = true;
        this.loading = false;
        this.form = { oldPassword: '', newPassword: '', confirmPassword: '' };
        setTimeout(() => this.isSuccessful = false, 3000);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Mot de passe actuel incorrect ou erreur serveur';
        this.loading = false;
      }
    });
  }
}
