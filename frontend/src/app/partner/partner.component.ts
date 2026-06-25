import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

interface Feature {
  title: string;
  description: string;
  icon: string;
}

interface PricingPlan {
  name: string;
  price: string;
  period: string;
  description: string;
  features: string[];
  isPopular?: boolean;
}

@Component({
  selector: 'app-partner',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './partner.component.html',
  styleUrls: ['./partner.component.css']
})
export class PartnerComponent {
  features: Feature[] = [
    { title: 'Gestion de File d\'Attente', description: 'Visualisez les réservations en temps réel, optimisez la file d\'attente physique de vos baies de lavage, et gérez l\'arrivée des clients par scan de code QR.', icon: 'queue' },
    { title: 'Shifts & Horaires de Travail', description: 'Définissez les shifts horaires de vos équipes, ajustez la capacité maximale de véhicules traitables par créneau et évitez toute surcharge de travail.', icon: 'shifts' },
    { title: 'Suivi Financier & KPIs', description: 'Accédez à des graphiques clairs affichant votre chiffre d\'affaires journalier, vos gains mensuels, ainsi que le détail de vos dépenses opérationnelles.', icon: 'finance' },
    { title: 'Gestion de l\'Inventaire', description: 'Suivez vos stocks de produits (shampooing auto, cires, chiffons microfibres) et recevez des alertes automatiques avant la rupture de stock.', icon: 'inventory' },
    { title: 'Abonnement Flexible', description: 'Bénéficiez d\'un abonnement transparent adapté à la taille de votre station, activable, modifiable ou suspendable directement depuis votre portail.', icon: 'subscription' }
  ];

  pricingPlans: PricingPlan[] = [
    {
      name: 'Plan Standard',
      price: '49 DT',
      period: 'mois',
      description: 'Idéal pour les stations de lavage auto individuelles souhaitant digitaliser leurs réservations.',
      features: [
        'Gestion d\'une seule station de lavage',
        'Module de réservation & Carte interactive',
        'Algorithme anti-surbooking standard',
        'Suivi de base des bénéfices journaliers',
        'Support client par email'
      ]
    },
    {
      name: 'Plan Professionnel',
      price: '89 DT',
      period: 'mois',
      description: 'Parfait pour les stations à forte affluence qui ont besoin d\'outils d\'analyse avancés.',
      features: [
        'Tout le plan Standard',
        'Gestion des shifts & Plannings d\'équipes',
        'Suivi de l\'inventaire et des stocks avec alertes',
        'Rapports financiers et KPIs détaillés',
        'Module d\'accueil physique par scan de code QR',
        'Support client prioritaire 7j/7'
      ],
      isPopular: true
    },
    {
      name: 'Plan Entreprise',
      price: 'Sur Mesure',
      period: 'devis',
      description: 'Pour les franchises, réseaux de stations de lavage ou besoins spécifiques.',
      features: [
        'Multi-stations de lavage centralisées',
        'Intégration d\'API sur mesure',
        'Accompagnement et formation de vos équipes sur site',
        'Conseiller dédié pour optimiser votre rentabilité',
        'Disponibilité garantie par SLA contractuel'
      ]
    }
  ];
}
