import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Maternite } from '../../services/maternite';
import { NgForm } from '@angular/forms';

@Component({
  selector: 'app-mise-ajour-cpn',
  imports: [],
  templateUrl: './mise-ajour-cpn.html',
  styleUrl: './mise-ajour-cpn.css',
})
export class MiseAjourCpn implements OnInit{
  idCpn!: number;
  patientNom = '';   // affiché en lecture seule

  cpn: any = { gestite: null, ethnie: '', patiePr: '', instrP: '', statusV: '' };
  constructor(
    private route: ActivatedRoute,
    private materniteService: Maternite,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
     this.idCpn = Number(this.route.snapshot.params['idcpn']);
  }
  updateCpn(form: NgForm): void {
    if (form.invalid) return;

    this.materniteService.update(this.idCpn, this.cpn).subscribe({
      next: () => {
        window.alert('Mise à jour de la CPN réussie !');
        this.retourListe();
      },
      error: (error) => {
        console.error('Erreur lors de la mise à jour de la CPN :', error);
        window.alert('Erreur lors de la mise à jour de la CPN. Veuillez réessayer.');
      }
    });
  }
   retourListe(): void {
    this.router.navigate(['/maternites']);
  }
}
