import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RealtimeTrackingService } from '../_services/realtime-tracking.service';
import { UserDashboardService } from '../_services/user-dashboard.service';
import { ActivatedRoute, RouterModule } from '@angular/router';

@Component({
  selector: 'app-tracking',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './tracking.component.html'
})
export class TrackingComponent implements OnInit, OnDestroy {
  sessionId!: number;
  currentStatus: 'WAITING' | 'IN_PROGRESS' | 'DRYING' | 'READY' | 'COMPLETED' = 'WAITING';
  progress = 25;
  estimatedTime = '15 min';
  carWashName = '';
  washTypeName = '';
  licensePlate = '';

  constructor(
    private route: ActivatedRoute,
    private trackingService: RealtimeTrackingService,
    private dashboardService: UserDashboardService
  ) {}

  ngOnInit(): void {
    this.sessionId = Number(this.route.snapshot.paramMap.get('id'));
    this.trackingService.connect(this.sessionId);
    
    // Fetch initial details
    this.dashboardService.getSessionDetails(this.sessionId).subscribe({
      next: (data) => {
        if (data) {
          this.currentStatus = data.status;
          this.carWashName = data.carWashName;
          this.washTypeName = data.washTypeName;
          this.licensePlate = data.licensePlate;
          this.updateProgress();
        }
      },
      error: (err) => console.error('Error fetching session details', err)
    });

    this.trackingService.getStatusUpdates().subscribe((update) => {
        if (update && update.status) {
            this.currentStatus = update.status;
            this.updateProgress();
        }
    });
  }

  ngOnDestroy(): void {
    this.trackingService.disconnect();
  }

  updateProgress() {
    switch(this.currentStatus) {
        case 'WAITING': this.progress = 25; this.estimatedTime = '20 min'; break;
        case 'IN_PROGRESS': this.progress = 50; this.estimatedTime = '10 min'; break;
        case 'DRYING': this.progress = 75; this.estimatedTime = '5 min'; break;
        case 'READY': this.progress = 100; this.estimatedTime = '0 min'; break;
        case 'COMPLETED': this.progress = 100; this.estimatedTime = '0 min'; break;
    }
  }

  confirmPickup() {
    this.dashboardService.confirmPickup(this.sessionId).subscribe({
      next: () => {
        this.currentStatus = 'COMPLETED';
        this.updateProgress();
      },
      error: (err) => console.error('Error confirming pickup', err)
    });
  }
}
