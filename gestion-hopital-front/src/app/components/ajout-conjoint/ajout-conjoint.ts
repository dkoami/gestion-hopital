import { Component } from '@angular/core';
import { Conjoint } from '../../services/conjoint';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-ajout-conjoint',
  imports: [FormsModule],
  templateUrl: './ajout-conjoint.html',
  styleUrl: './ajout-conjoint.css',
})
export class AjoutConjoint {
  idCpn!: number;

  conjoint = {
    nomEp: '',
    enfV: 0,
    enfM: 0,
    instrc: '',
    prof: ''
  };
  constructor(private conjointSevice: Conjoint, private route: ActivatedRoute,
    private router: Router) {}

 ngOnInit() {
    this.idCpn = Number(this.route.snapshot.paramMap.get('idCpn'));
  }

 messageErreur = '';

enregistrer() {

  if (!this.idCpn) {
    alert('Veuillez sélectionner un CPN.');
    return;
  }

  this.messageErreur = '';

  this.conjointSevice.enregistrer(this.idCpn, this.conjoint).subscribe({

    next: (response) => {
      alert('Conjoint enregistré avec succès !');

      this.router.navigate(['/listeConjoint']);
    },
    error: (err) => {
     console.error('Erreur :', err);
    if (err.status === 404) {
      alert(err.error?.message);
    } else {
    alert(err.error?.message || 'Une erreur est survenue.');
  }
}
  });
}
}
