import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Accouchement } from '../../services/accouchement';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-detail-accouhement',
  imports: [CommonModule, RouterLink,FormsModule],
  templateUrl: './detail-accouhement.html',
  styleUrl: './detail-accouhement.css',
})
export class DetailAccouhement implements OnInit {
  accouchement: any = null;
  erreur = '';

  constructor(
    private route: ActivatedRoute,
    private accouchementService: Accouchement,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    const idAccouch = Number(this.route.snapshot.paramMap.get('idAccouch'));

    this.accouchementService.detail(idAccouch).subscribe({
      next: (data) => {
        this.accouchement = data;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.erreur = err.status === 404
          ? 'Accouchement introuvable.'
          : 'Erreur lors du chargement du détail.';
        this.cdr.markForCheck();
      }
    });
  }
}