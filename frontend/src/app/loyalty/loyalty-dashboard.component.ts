import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LoyaltyService } from '../_services/loyalty.service';
import { BadgeService } from '../_services/badge.service';
import { ReferralService } from '../_services/referral.service';
import { UserNavbarComponent } from '../navbar/user-navbar.component';

@Component({
  selector: 'app-loyalty-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, UserNavbarComponent],
  templateUrl: './loyalty-dashboard.component.html'
})
export class LoyaltyDashboardComponent implements OnInit {
  points: number = 0;
  pointsHistory: any[] = [];
  allBadges: any[] = [];
  myBadges: any[] = [];
  referralCode: string = '';
  inputCode: string = '';
  loading = true;
  feedbackMsg = '';
  feedbackType = '';

  constructor(
    private loyaltyService: LoyaltyService,
    private badgeService: BadgeService,
    private referralService: ReferralService
  ) {}

  ngOnInit() {
    this.loadDashboardData();
  }

  loadDashboardData() {
    // Note: Pour une UI fluide avant de bind le vrai backend, on simule l'état initial :
    this.points = 250; 
    this.allBadges = [
      { id: 1, name: 'Premier Lavage', description: 'Effectuez votre première commande', requiredPoints: 0 },
      { id: 2, name: 'Client Fidèle', description: 'Atteignez 100 points', requiredPoints: 100 },
      { id: 3, name: 'Collectionneur', description: 'Atteignez 500 points', requiredPoints: 500 },
      { id: 4, name: 'Ambassadeur', description: 'Parrainez 5 amis', requiredPoints: 1000 }
    ];
    this.myBadges = [
      { id: 1, name: 'Premier Lavage', description: 'Effectuez votre première commande' },
      { id: 2, name: 'Client Fidèle', description: 'Atteignez 100 points' }
    ];
    this.referralCode = 'WASH-XY95JK';
    this.pointsHistory = [
      { createdAt: new Date(), amount: 50, reason: "Achat Boutique" },
      { createdAt: new Date(Date.now() - 86400000), amount: 100, reason: "Parrainage réussi" }
    ];
    this.loading = false;
  }

  applyCode() {
    if(!this.inputCode) return;
    this.referralService.applyReferralCode(this.inputCode).subscribe({
      next: (res) => {
        this.feedbackMsg = "Code appliqué ! +50 points.";
        this.feedbackType = "success";
        this.points += 50;
      },
      error: (err) => {
        this.feedbackMsg = "Code invalide.";
        this.feedbackType = "error";
      }
    });
  }

  hasBadge(badgeId: number): boolean {
    return this.myBadges.some(b => b.id === badgeId);
  }

  copyCode() {
    navigator.clipboard.writeText(this.referralCode).then(() => {
        this.feedbackMsg = "Code copié dans le presse-papier !";
        this.feedbackType = "success";
        setTimeout(() => this.feedbackMsg = '', 3000);
    });
  }
}
