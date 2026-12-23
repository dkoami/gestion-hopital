import { ChangeDetectorRef, Component } from '@angular/core';
import { Conjoint } from '../../services/conjoint';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-conjoint-liste',
  imports: [CommonModule,FormsModule],
  templateUrl: './conjoint-liste.html',
  styleUrl: './conjoint-liste.css',
})
export class ConjointListe {

  constructor(
    private conjointService: Conjoint,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}
  conjoints: any[] = [];
  chargement = false;
  motCle = '';
  motCleAffiche = '';
  rechercheActive = false;
  erreur = '';
   ngOnInit(): void {
    this.chargerConjoints();
  }
    chargerConjoints(): void {
    this.chargement = true;
    this.erreur = '';

    this.conjointService.listerConjoints().subscribe({
      next: (data) => {
        this.conjoints = data;
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erreur lors du chargement des conjoints', err);
        this.erreur = 'Impossible de charger la liste des conjoints.';
        this.chargement = false;
        this.cdr.detectChanges();
      }
    });
  }
   modifierConjoint(idConj: number): void {
    this.router.navigate(['/modifierConjoint', idConj]);
  }

rechercher(): void {
  const mc = this.motCle.trim();

  if (!mc) {
    this.reinitialiser();
    return;
  }

  this.erreur = '';

  this.conjointService.rechercher(mc).subscribe({
    next: (data) => {
      console.log('Résultat recherche :', data);
      this.conjoints = data ?? [];
      this.rechercheActive = true;
      this.motCleAffiche = mc;
      this.cdr.markForCheck();
    },
    error: (err) => {
      console.error('Erreur lors de la recherche :', err);
      this.erreur = `La recherche a échoué (code ${err.status}).`;
      this.cdr.markForCheck();
    },
  });
}

listerConjoints(): void {
  this.erreur = '';

  this.conjointService.listerConjoints().subscribe({
    next: (data) => {
      console.log('Tous les conjoints :', data);
      this.conjoints = data ?? [];
      this.cdr.markForCheck();
    },
    error: (err) => {
      console.error(err);
      this.erreur = `Impossible de charger les conjoints (code ${err.status}).`;
      this.cdr.markForCheck();
    },
  });
}

reinitialiser(): void {
  this.motCle = '';
  this.motCleAffiche = '';
  this.rechercheActive = false;
  this.listerConjoints();
}

}
