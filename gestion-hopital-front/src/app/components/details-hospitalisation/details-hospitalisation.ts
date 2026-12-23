import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CommonModule, DatePipe } from '@angular/common';
import { Sejour } from '../../services/sejour';

@Component({
  selector: 'app-details-hospitalisation',
  imports: [CommonModule, DatePipe,RouterLink],
  templateUrl: './details-hospitalisation.html',
  styleUrl: './details-hospitalisation.css',
})
export class DetailsHospitalisation implements OnInit {
  details = signal<any>(null);
  chargement = signal(false);
  messageErreur = signal('');

  constructor(
    private route: ActivatedRoute,
    private sejourService: Sejour
  ) {}

  ngOnInit(): void {
    const sid = Number(this.route.snapshot.paramMap.get('sid'));
    console.log('SID :', sid);
    this.afficherDetails(sid);
  }

  afficherDetails(sid: number): void {
    this.chargement.set(true);
    this.messageErreur.set('');

    this.sejourService.afficherDetailsPatientHospitalise(sid).subscribe({
      next: (data) => {
        this.details.set(data);
        this.chargement.set(false);
      },
      error: (err) => {
        this.messageErreur.set(
          err.status === 404
            ? 'Séjour introuvable.'
            : 'Erreur lors du chargement des détails du patient.'
        );
        this.chargement.set(false);
      },
    });
  }
}