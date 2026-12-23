import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { Maternite } from '../../services/maternite';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Patient } from '../../services/patient';

@Component({
  selector: 'app-ajout-maternite',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './ajout-maternite.html',
  styleUrl: './ajout-maternite.css',
})
export class AjoutMaternite implements OnInit {

  // Déclaration des variables nécessaires
  termeRecherche: string = '';
  listePatientes: any[] = [];
  toutesLesPatientes: any[] = [];

  patienteSelectionnee: any = null;
  pid!: string;

  cpnReq: any = {
    gestite: null,
    ethnie: '',
    patiePr: '',
    instrP: '',
    statusV: ''
  };

  constructor(
    private materniteService: Maternite,
    private patientService: Patient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    // Charger la liste des patientes au démarrage du composant
    this.chargerPatientes();
  }

  chargerPatientes(): void {
    this.patientService.lister().subscribe({
      next: (response: any) => {
        this.toutesLesPatientes = response;
        this.listePatientes = this.toutesLesPatientes;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des patientes :', error);
      }
    });
  }

  rechercherPatiente(): void {
    if (!this.termeRecherche || this.termeRecherche.trim() === '') {
      this.listePatientes = this.toutesLesPatientes;
      return;
    }

    const terme = this.termeRecherche.toLowerCase();
    
    // Filtrage local basé sur le nom ou le prénom
    this.listePatientes = this.toutesLesPatientes.filter(p => 
      (p.nom && p.nom.toLowerCase().includes(terme)) || 
      (p.prenom && p.prenom.toLowerCase().includes(terme))
    );
  }

  selectionnerPatiente(patient: any): void {
    this.patienteSelectionnee = patient;
    this.pid = patient ? patient.pid : '';
  }

  creerCpn(): void {
    if (!this.pid) {
      alert('Identifiant de la patiente introuvable');
      return;
    }

    this.materniteService.creerCpn(this.pid, this.cpnReq).subscribe({
      next: (response) => {
        console.log('CPN enregistrée avec succès :', response);
        alert('Consultation prénatale enregistrée avec succès');
        this.router.navigate(['maternites']);
      },
      error: (error) => {
        console.error('Erreur lors de la création de la CPN :', error);
        alert(error.error?.message || 'Une erreur est survenue lors de l’enregistrement');
      }
    });
  }
}