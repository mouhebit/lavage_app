import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../_services/auth.service';
import { ActivatedRoute, RouterModule, Router } from '@angular/router';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './reset-password.component.html'
})
export class ResetPasswordComponent implements OnInit {
  token: string = '';
  newPassword: string = '';
  confirmPassword: string = '';
  isSuccess: boolean = false;
  isError: boolean = false;
  errorMessage: string = '';
  isLoading: boolean = false;

  constructor(
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    if (!this.token) {
      this.isError = true;
      this.errorMessage = "Jeton de réinitialisation manquant ou invalide.";
    }
  }

  onSubmit(): void {
    if (this.newPassword !== this.confirmPassword) {
      this.isError = true;
      this.errorMessage = "Les mots de passe ne correspondent pas.";
      return;
    }

    this.isLoading = true;
    this.isError = false;
    this.authService.resetPassword(this.token, this.newPassword).subscribe({
      next: () => {
        this.isSuccess = true;
        this.isLoading = false;
        setTimeout(() => this.router.navigate(['/login']), 3000);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || "Impossible de réinitialiser le mot de passe.";
        this.isError = true;
        this.isLoading = false;
      }
    });
  }
}
