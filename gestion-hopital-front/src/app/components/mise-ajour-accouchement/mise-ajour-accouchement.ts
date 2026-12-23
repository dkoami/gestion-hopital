import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Accouchement } from '../../services/accouchement';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-mise-ajour-accouchement',
  imports: [FormsModule, CommonModule],
  templateUrl: './mise-ajour-accouchement.html',
  styleUrl: './mise-ajour-accouchement.css',
})
export class MiseAjourAccouchement implements OnInit {
  idAccouch!: number;
  chargement = false;
  messageErreur = '';
  accouchement: any = {};

  constructor(
    private accouchementService: Accouchement,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.idAccouch = Number(this.route.snapshot.paramMap.get('idAccouch'));

    if (!Number.isInteger(this.idAccouch) || this.idAccouch <= 0) {
      this.messageErreur = 'Identifiant accouchement invalide.';
      return;
    }

    this.chargerAccouchement();
  }

  chargerAccouchement(): void {
    this.chargement = true;

    this.accouchementService.detail(this.idAccouch).subscribe({
      next: (data: any) => {
        this.accouchement = {
          ...data,
          status: data.status ?? '',
          dateEntr: data.dateEntr?.slice(0, 10) ?? null,
          dateSort: data.dateSort?.slice(0, 10) ?? null,
        };
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: (err: any) => {
        console.error('Erreur chargement', err);
        this.messageErreur = `Chargement impossible (code ${err.status}).`;
        this.chargement = false;
        this.cdr.detectChanges();
      }
    });
  }

  modifierAccouchement(): void {
    this.messageErreur = '';
    this.accouchementService.modifier(this.idAccouch, this.accouchement).subscribe({
      next: () => this.router.navigate(['/listeAccouchement']),
      error: (err: any) => {
        console.error('Erreur modification', err);
        this.messageErreur = `Modification impossible (code ${err.status}).`;
        this.cdr.detectChanges();
      }
    });
  }

}