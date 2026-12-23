import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Accouchement } from '../../services/accouchement';
import { Patient } from '../../services/patient';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-ajout-accouchement',
  imports: [CommonModule, FormsModule],
  templateUrl: './ajout-accouchement.html',
  styleUrl: './ajout-accouchement.css',
})
export class AjoutAccouchement implements OnInit {

  toutesLesPatientes: any[] = [];
  listePatientes: any[] = [];
  messageErreur: string = '';
  messageSucces: string = '';
  patienteSelectionnee: any = null;

  accouchement: any = {
    idCpn: null,
    pid: null,
    medecinTr: '',
    dateEntr: '',
    dateSort: '',
    status: '',
    dign: '',
    evolution: '',
    cause: '',
    rq: '',
    cgn: ''
  };

  constructor(
    private accouchementService: Accouchement,
    private patientService: Patient,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.chargerPatientes();
  }

  chargerPatientes(): void {
    this.patientService.lister().subscribe({
      next: (response: any) => {
        this.toutesLesPatientes = response;
        this.listePatientes = this.toutesLesPatientes;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des patientes :', error);
      }
    });
  }

  selectionnerPatiente(pid: string): void {
    this.patienteSelectionnee = this.toutesLesPatientes.find(
      (p: any) => String(p.pid) === String(pid)
    );

    this.accouchement.pid = this.patienteSelectionnee?.pid ?? null;
  }

  enregistrerAccouchement(): void {
    this.messageErreur = '';
    this.messageSucces = '';

    if (!this.patienteSelectionnee) {
      this.messageErreur = 'Veuillez sélectionner une patiente.';
      this.cdr.detectChanges();
      return;
    }

    const nettoye: any = {};
    Object.keys(this.accouchement).forEach((k) => {
      const v = this.accouchement[k];
      nettoye[k] = (v === '' || v === undefined) ? null : v;
    });

    const req = {
      ...nettoye,
      pid: this.patienteSelectionnee.pid,
      idCpn: this.accouchement.idCpn
        ? Number(this.accouchement.idCpn)
        : null
    };

    this.accouchementService.enregistrer(req).subscribe({
      next: (response) => {
        this.messageSucces = 'Accouchement enregistré avec succès.';
        console.log('Accouchement enregistré :', response);
        this.router.navigate(['/listeAccouchement']);
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors de l’enregistrement :', error);

        let messageBackend = '';
        if (typeof error?.error === 'string') {
          try {
            const parsed = JSON.parse(error.error);
            messageBackend = parsed?.message || '';
          } catch {
            messageBackend = error.error;
          }
        } else {
          messageBackend = error?.error?.message || '';
        }

        if (error?.status === 409) {
          this.messageErreur =
            messageBackend ||
            'Un accouchement est déjà enregistré pour cette patiente ';
        } else if (error?.status === 0) {
          this.messageErreur =
            'Impossible de contacter le serveur. Vérifiez votre connexion.';
        } else {
          this.messageErreur =
            messageBackend ||
            'Une erreur est survenue lors de l’enregistrement.';
        }

        this.cdr.detectChanges();
        window.scrollTo({ top: 0, behavior: 'smooth' });
      }
    });
  }
}
