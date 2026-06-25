import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DragDropModule, CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { AdminQueueService, VehicleSession } from '../_services/admin-queue.service';
import { CheckinModalComponent } from '../checkin-modal/checkin-modal.component';
import { AuthService } from '../_services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-queue-management',
  standalone: true,
  imports: [CommonModule, FormsModule, DragDropModule, CheckinModalComponent],
  templateUrl: './queue-management.component.html'
})
export class QueueManagementComponent implements OnInit, OnDestroy {
  waiting: VehicleSession[] = [];
  inProgress: VehicleSession[] = [];
  drying: VehicleSession[] = [];
  ready: VehicleSession[] = [];

  searchTerm = '';
  totalVehicles = 0;
  avgWaitTime = '12 min';
  isModalOpen = false;

  private pollingInterval: any;

  constructor(
    private queueService: AdminQueueService,
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.loadData();
    // // Polling désactivé en développement si absence d'API pour éviter du spam console
    // this.pollingInterval = setInterval(() => this.loadData(), 5000);
  }

  ngOnDestroy(): void {
    if (this.pollingInterval) clearInterval(this.pollingInterval);
  }

  loadData() {
    this.queueService.getQueue().subscribe({
      next: (data) => {
        this.distributeData(data);
      },
      error: () => {
        // Fallback Mocks
        const mocks: VehicleSession[] = [
          { id: 1, licensePlate: '123 TN 4567', clientName: 'Jihed', washType: 'Complet', status: 'WAITING', arrivalTime: new Date(Date.now() - 1500000), isReservation: true },
          { id: 2, licensePlate: '999 TN 1234', clientName: 'Anonyme', washType: 'Express', status: 'IN_PROGRESS', arrivalTime: new Date(Date.now() - 2500000), isReservation: false },
          { id: 3, licensePlate: '654 TN 9876', clientName: 'Sami', washType: 'Lustrage', status: 'DRYING', arrivalTime: new Date(Date.now() - 3600000), isReservation: true },
          { id: 4, licensePlate: '111 TN 2222', clientName: 'Anonyme', washType: 'Moteur', status: 'WAITING', arrivalTime: new Date(Date.now() - 400000), isReservation: false }
        ];
        this.distributeData(mocks);
      }
    });
  }

  distributeData(data: VehicleSession[]) {
    this.totalVehicles = data.length;
    // On réinitialise pour éviter duplication
    this.waiting = data.filter(s => s.status === 'WAITING');
    this.inProgress = data.filter(s => s.status === 'IN_PROGRESS');
    this.drying = data.filter(s => s.status === 'DRYING');
    this.ready = data.filter(s => s.status === 'READY');
  }

  drop(event: CdkDragDrop<VehicleSession[]>) {
    // Si déposé dans la même colonne (réarrangement manuel intra-colonne)
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      this.reorderAPI(event.container.data);
    } else {
      // Déplacement horizontal inter-colonne (changement de statut)
      transferArrayItem(
        event.previousContainer.data,
        event.container.data,
        event.previousIndex,
        event.currentIndex,
      );

      // On identifie la nouvelle colonne depuis l'ID html de la container list
      const droppedSession = event.container.data[event.currentIndex];
      let newStatus = 'WAITING';
      if (event.container.id === 'cdk-drop-list-inprogress') newStatus = 'IN_PROGRESS';
      if (event.container.id === 'cdk-drop-list-drying') newStatus = 'DRYING';
      if (event.container.id === 'cdk-drop-list-ready') newStatus = 'READY';

      droppedSession.status = newStatus;

      this.queueService.updateSessionStatus(droppedSession.id, newStatus).subscribe({
        next: () => { },
        error: (err) => console.log("Simulating status updated to", newStatus)
      });
    }
  }

  reorderAPI(list: VehicleSession[]) {
    const orderedIds = list.map(x => x.id);
    this.queueService.reorderQueue(orderedIds).subscribe({
      error: () => console.log('Reorder mock saved')
    });
  }

  setReadyForce(session: VehicleSession) {
    // On retire des anciennes piles (simulation locale)
    this.waiting = this.waiting.filter(x => x.id !== session.id);
    this.inProgress = this.inProgress.filter(x => x.id !== session.id);
    this.drying = this.drying.filter(x => x.id !== session.id);

    session.status = 'READY';
    this.ready.unshift(session);
  }

  openCheckinModal() {
    this.isModalOpen = true;
  }

  onCheckinSuccess() {
    this.loadData();
    // On pourrait ajouter un toast ici
    alert("Véhicule ajouté avec succès !");
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  get filteredWaiting() { return this.waiting.filter(v => v.licensePlate.includes(this.searchTerm)); }
  get filteredInProgress() { return this.inProgress.filter(v => v.licensePlate.includes(this.searchTerm)); }
  get filteredDrying() { return this.drying.filter(v => v.licensePlate.includes(this.searchTerm)); }
  get filteredReady() { return this.ready.filter(v => v.licensePlate.includes(this.searchTerm)); }
}
