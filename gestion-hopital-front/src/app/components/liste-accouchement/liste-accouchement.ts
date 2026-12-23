import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Accouchement } from '../../services/accouchement';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-liste-accouchement',
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './liste-accouchement.html',
  styleUrl: './liste-accouchement.css',
})
export class ListeAccouchement implements OnInit {
  accouchements: any[] = [];
  motCle = '';
  rechercheActive = false;
  motCleAffiche = '';
  erreur = '';

  constructor(
    private accouchementService: Accouchement,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.chargerAccouchements();
  }

  chargerAccouchements(): void {
    this.accouchementService.lister().subscribe({
      next: (data) => {
        this.accouchements = data ?? [];
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Erreur lors du chargement des accouchements :', err);
        this.accouchements = [];
        this.cdr.markForCheck();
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

    this.accouchementService.rechercher(mc).subscribe({
      next: (data) => {
        this.accouchements = data ?? [];
        this.rechercheActive = true;
        this.motCleAffiche = mc;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Erreur lors de la recherche :', err);
        this.accouchements = [];
        this.rechercheActive = true;
        this.motCleAffiche = mc;
        this.cdr.markForCheck();
      }
    });
  }

  reinitialiser(): void {
    this.motCle = '';
    this.rechercheActive = false;
    this.motCleAffiche = '';
    this.chargerAccouchements();
  }

  detail(idAccouch: number): void {
    if (idAccouch) {
      this.router.navigate(['/detailAccouchement', idAccouch]);
    }
  }
   modifierAccouchement(idAccouch: number): void{
    if (idAccouch) {
      this.router.navigate(['/ajourAccouchement', idAccouch]);
    }
  }
}