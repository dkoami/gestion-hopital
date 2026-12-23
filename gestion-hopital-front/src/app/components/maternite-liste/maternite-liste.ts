
import { ChangeDetectorRef, Component, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Maternite } from '../../services/maternite';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-maternite-liste',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './maternite-liste.html',
  styleUrl: './maternite-liste.css',
})
export class MaterniteListe implements OnInit {

  cpns: any[] = [];
  recherchePid = '';

  private platformId = inject(PLATFORM_ID);
  private cdr = inject(ChangeDetectorRef);

  constructor(private materniteService: Maternite,private router:Router) {}

  motCle = '';
  motCleAffiche = '';
  rechercheActive = false;

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.listerCpns();
    }
  }

  // ==============================
  // AFFICHER TOUTES LES CPN
  // ==============================
  listerCpns() {
  console.log('listerCpns appelée');

  this.materniteService.getAll().subscribe({
    next: (data) => {
      this.cpns = data;

      this.cdr.markForCheck();

      console.log('Toutes les CPN :', data);
      console.log('Premier CPN :', this.cpns[0]);
      console.log('Identifiant CPN :', this.cpns[0]?.idCpn);
      console.log('Attributs disponibles :',
        Object.keys(this.cpns[0] || {})
      );
    },
    error: (err) => {
      console.error('Erreur lors du chargement des CPN', err);
    }
  });
}
rechercher(): void {
  const mc = this.motCle.trim();

  // Champ vide : on revient à la liste complète
  if (!mc) {
    this.reinitialiser();
    return;
  }

  this.materniteService.rechercher(mc).subscribe({
    next: (data) => {
      this.cpns = data ?? [];
      this.rechercheActive = true;
      this.motCleAffiche = mc;
      this.cdr.markForCheck();
    },
    error: (err) => {
      console.error('Erreur lors de la recherche :', err);
      this.cpns = [];
      this.rechercheActive = true;
      this.motCleAffiche = mc;
      this.cdr.markForCheck();
    }
  });
}

reinitialiser(): void {
  this.motCle = '';
  this.motCleAffiche = '';
  this.rechercheActive = false;
  this.listerCpns();
}
  // ==============================
  // RECHERCHER LES CPN PAR PATIENT
  // ==============================
  rechercherParPatient(): void {
    if (!this.recherchePid.trim()) {
      this.listerCpns();
      return;
    }

    this.materniteService.getByPatient(this.recherchePid.trim()).subscribe({
      next: (data) => {
        this.cpns = data;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Erreur de recherche', err);
        this.cpns = [];
        this.cdr.markForCheck();
      }
    });
  }

  // ==============================
  // AFFICHER LE STATUT VACCINAL
  // ==============================
  afficherStatutVaccinal(statusV: string | null | undefined): string {

    const statut = statusV?.trim().toUpperCase();

    switch (statut) {
      case 'A_JOUR':
        return 'À jour';

      case 'NON_A_JOUR':
        return 'Non à jour';

      case 'EN_COURS':
        return 'En cours';

      default:
        return 'Non renseigné';
    }
  }

  // ==============================
  // COULEUR DU BADGE VACCINAL
  // ==============================
  classeStatutVaccinal(statusV: string | null | undefined): string {

    const statut = statusV?.trim().toUpperCase();

    switch (statut) {
      case 'A_JOUR':
        return 'bg-success';

      case 'NON_A_JOUR':
        return 'bg-danger';

      case 'EN_COURS':
        return 'bg-warning text-dark';

      default:
        return 'bg-secondary';
    }
  }

  // ==============================
  // SUPPRIMER UNE CPN
  // ==============================
  supprimer(idCpn: number): void {
    if (confirm('Voulez-vous vraiment supprimer cette CPN ?')) {
      this.materniteService.delete(idCpn).subscribe({
        next: () => {
          alert('CPN supprimée avec succès !');
          this.listerCpns();
        },
        error: (err) => {
          console.error(err);
          alert(err.error?.message || 'Impossible de supprimer cette CPN.');
        }
      });
    }
  }
  modifierCpn(idCpn: number): void{
    if (idCpn) {
      this.router.navigate(['/ajourCpn', idCpn]);
    }
  }
}
