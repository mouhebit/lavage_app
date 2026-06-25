import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

interface Counter {
  value: string;
  label: string;
  description: string;
  icon: string;
}

interface Feature {
  title: string;
  description: string;
  icon: string;
  badge?: string;
}

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent {
  counters: Counter[] = [
    { value: '15+', label: 'Stations Actives', description: 'Partout en Tunisie', icon: 'map-pin' },
    { value: '10 000+', label: 'Lavages Effectués', description: 'Commandes traitées', icon: 'check-circle' },
    { value: '4.9/5', label: 'Satisfaction', description: 'Avis de nos clients', icon: 'star' },
    { value: '99.9%', label: 'Disponibilité', description: 'Service en ligne', icon: 'shield' }
  ];

  featuresClient: Feature[] = [
    { title: 'Carte Interactive', description: 'Trouvez et localisez la station de lavage auto la plus proche en un clin d\'œil.', icon: 'map' },
    { title: 'Réservation en Ligne', description: 'Choisissez vos types de lavage et réservez instantanément votre créneau idéal.', icon: 'calendar' },
    { title: 'Fidélité & Récompenses', description: 'Cumulez des points à chaque lavage, débloquez des badges exclusifs et profitez d\'un parrainage généreux.', icon: 'gift' },
    { title: 'Suivi Temps Réel', description: 'Suivez la progression de votre lavage auto en direct grâce à nos WebSockets intégrés.', icon: 'clock', badge: 'Live' }
  ];
}
