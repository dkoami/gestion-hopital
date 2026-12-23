import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { Bon } from '../../services/bon';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-bon-liste',
  imports: [
    RouterLink,
    RouterLinkActive, 
    DecimalPipe,
    FormsModule,
    DatePipe],
  templateUrl: './bon-liste.html',
  styleUrl: './bon-liste.css',
})
export class BonListe implements OnInit {

  private cdr = inject(ChangeDetectorRef);

  bons: any[] = [];
  loading: boolean = true;
  errorMessage: string = '';

  constructor(private bonService: Bon, private router: Router) {}

  ngOnInit(): void {
    this.chargerBons();
  }

  chargerBons(): void {
    this.loading = true;
    this.errorMessage = '';

    this.bonService.lister().subscribe({
      next: (data) => {
        this.bons = data;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Erreur lors du chargement des bons :', err);
        this.errorMessage = 'Impossible de charger les bons de consultation.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }
    searchTerm: string = '';

  onSearchChange(): void {
    const term = this.searchTerm.trim();

    if (term.length > 0) {
      this.bonService. rechercherBons(term).subscribe({
        next: (data) => {
          this.bons = data ?? [];   // null si le backend renvoie 204
          this.cdr.markForCheck();
        },
        error: (err) => console.error('Erreur de recherche :', err)
      });
    } else {
      this.chargerBons();           // champ vide : liste complète
    }
  }
  modifierBon(bid: String): void{

    if (bid) {
      this.router.navigate(['/modifierBon', bid]);
    }
  }
}