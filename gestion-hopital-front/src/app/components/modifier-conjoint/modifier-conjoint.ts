import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Conjoint } from '../../services/conjoint';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-modifier-conjoint',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './modifier-conjoint.html',
  styleUrl: './modifier-conjoint.css',
})
export class ModifierConjoint implements OnInit {

  idConj!: number;

  chargement = false;
  erreur = '';
  message = '';

  conjoint: any = {
    nomEp: '',
    enfV: 0,
    enfM: 0,
    instrc: '',
    prof: ''
  };

  constructor(
    private conjointService: Conjoint,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    this.idConj = Number(
      this.route.snapshot.paramMap.get('idConj')
    );

    if (!Number.isInteger(this.idConj) || this.idConj <= 0) {
      this.erreur = 'Identifiant conjoint invalide.';
      return;
    }

    this.chargerConjoint();
  }

  chargerConjoint(): void {

    this.chargement = true;
    this.erreur = '';

    this.conjointService.afficherConjoint(this.idConj)
      .subscribe({
        next: (data) => {

          console.log('Données reçues :', data);

          this.conjoint = {
            nomEp: data.nomEp ?? '',
            enfV: data.enfV ?? 0,
            enfM: data.enfM ?? 0,
            instrc: data.instrc ?? '',
            prof: data.prof ?? ''
          };

          this.chargement = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Erreur chargement conjoint', err);
          this.erreur = 'Impossible de récupérer le conjoint.';
          this.chargement = false;
          this.cdr.detectChanges();
        }
      });
  }

  modifierConjoint(): void {

    this.message = '';
    this.erreur = '';

    this.conjointService.modifier(
      this.idConj,
      this.conjoint
    ).subscribe({
      next: () => {
        this.message = 'Modification effectuée avec succès !';
        this.cdr.detectChanges();
        this.redirige();
      },
      error: (err) => {
        console.error('Erreur modification', err);
        this.erreur = 'Erreur lors de la modification.';
        this.cdr.detectChanges();
      }
    });
  }

  redirige(): void {
    this.router.navigate(['/conjoints']);
  }
}