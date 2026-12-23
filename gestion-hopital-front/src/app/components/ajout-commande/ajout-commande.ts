import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Commande } from '../../services/commande';

interface LigneForm {
  idTemp: number;
  nomMed: string;
  prix: number;
  qte: number;
  idCateg: number | null;
}

@Component({
  selector: 'app-ajout-commande',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './ajout-commande.html',
  styleUrl: './ajout-commande.css',
})
export class AjoutCommande implements OnInit {

  private compteurLigne = 0;

  constructor(
    private commandeService: Commande,
    private cdr: ChangeDetectorRef
  ) {}

  // Données provenant du backend
  grossistes: any[] = [];
  categories: any[] = [];
  lignesCommande: any[] = [];

  // Formulaire
  idGrossiste: number | null = null;
  dateJour = new Date().toLocaleDateString('fr-FR');

  lignesForm: LigneForm[] = [];

  // États de l'interface
  chargement = false;
  message = '';
  erreur = '';

  ngOnInit(): void {
    this.chargerDonneesInitiales();
  }

  // ---------- Getters ----------

  get nombreArticles(): number {
    return this.lignesForm.length;
  }

  get totalForm(): number {
    return this.lignesForm.reduce(
      (total, ligne) => total + Number(ligne.qte || 0) * Number(ligne.prix || 0),
      0
    );
  }

  get nombreLignesEnCours(): number {
    return this.lignesCommande.length;
  }

  get totalCommandesEnCours(): number {
    return this.lignesCommande.reduce(
      (total, ligne) => total + Number(ligne.sousTotal || 0),
      0
    );
  }

  // ---------- Utilitaire ----------

  // Le backend renvoie du texte brut (ResponseEntity<String> / handler d'exceptions)
  private lireErreur(err: any, defaut: string): string {
    if (typeof err?.error === 'string' && err.error) {
      return err.error;
    }
    return err?.error?.message || defaut;
  }

  // ---------- Chargement ----------

  chargerDonneesInitiales(): void {

    this.commandeService.getGrossistes().subscribe({
      next: (data: any[]) => {
        console.log('Grossistes reçus :', data);
        this.grossistes = data;
        this.cdr.markForCheck();
      },
      error: (err: any) => {
        console.error('Erreur chargement grossistes', err);
        this.erreur = 'Impossible de charger les grossistes.';
        this.cdr.markForCheck();
      }
    });

    this.commandeService.getCategories().subscribe({
      next: (data: any[]) => {
        console.log('Catégories reçues :', data);
        this.categories = data;
        this.cdr.markForCheck();
      },
      error: (err: any) => {
        console.error('Erreur chargement catégories', err);
        this.erreur = 'Impossible de charger les catégories.';
        this.cdr.markForCheck();
      }
    });

    this.chargerLignes();
  }

  chargerLignes(): void {
    this.commandeService.getLignesCommande().subscribe({
      next: (data: any[]) => {
        console.log('Lignes reçues :', data);
        this.lignesCommande = data;
        this.cdr.markForCheck();
      },
      error: (err: any) => {
        console.error('Erreur chargement lignes', err);
        this.cdr.markForCheck();
      }
    });
  }

  // ---------- Gestion des lignes du formulaire ----------

  ajouterLigneForm(): void {
    const nouvelleLigne: LigneForm = {
      idTemp: ++this.compteurLigne,
      nomMed: '',
      prix: 0,
      qte: 1,
      idCateg: null
    };

    this.lignesForm = [...this.lignesForm, nouvelleLigne];
    this.cdr.markForCheck();
  }

  supprimerLigneForm(idTemp: number): void {
    if (this.lignesForm.length <= 1) {
      this.erreur = 'La commande doit contenir au moins une ligne.';
      this.cdr.markForCheck();
      return;
    }

    this.lignesForm = this.lignesForm.filter(l => l.idTemp !== idTemp);
    this.erreur = '';
    this.cdr.markForCheck();
  }

  // ---------- Données envoyées au backend ----------

  get nouvelleCommandeData() {
    return {
      grossiste: {
        gid: Number(this.idGrossiste)
      },
      lignes: this.lignesForm.map(ligne => ({
        qte: Number(ligne.qte),
        prix: Number(ligne.prix),
        produit: {
          nomMed: ligne.nomMed.trim(),
          prix: Number(ligne.prix),
          qte: Number(ligne.qte),
          categori: {
            caid: Number(ligne.idCateg)
          }
        }
      }))
    };
  }

  // ---------- Création ----------

  onSubmitCommande(): void {

    this.message = '';
    this.erreur = '';

    if (!this.idGrossiste) {
      this.erreur = 'Veuillez sélectionner un grossiste.';
      return;
    }

    if (this.lignesForm.length === 0) {
      this.erreur = 'Ajoutez au moins un médicament.';
      return;
    }

    const ligneInvalide = this.lignesForm.some(ligne =>
      !ligne.nomMed.trim() ||
      ligne.prix < 0 ||
      ligne.qte <= 0 ||
      !ligne.idCateg
    );

    if (ligneInvalide) {
      this.erreur = 'Veuillez vérifier les informations des médicaments.';
      return;
    }

    this.chargement = true;

    this.commandeService.creerCommande(this.nouvelleCommandeData).subscribe({

      next: () => {
        this.message = 'Commande enregistrée avec succès.';
        this.idGrossiste = null;

        this.lignesForm = [];
        this.ajouterLigneForm();

        this.chargement = false;
        this.chargerLignes();
        this.cdr.markForCheck();
      },

      error: (err: any) => {
        console.error('Erreur lors de la création', err);
        this.erreur = this.lireErreur(
          err,
          'Une erreur est survenue lors de la création de la commande.'
        );
        this.chargement = false;
        this.cdr.markForCheck();
      }
    });
  }

  // ---------- Suppression d'une ligne enregistrée ----------

  onSupprimerLigne(ligneId: number): void {

    if (!ligneId) {
      this.erreur = 'Identifiant de ligne introuvable (lic manquant dans la réponse du backend).';
      return;
    }

    if (!confirm('Voulez-vous vraiment supprimer cette ligne ?')) {
      return;
    }

    this.commandeService.supprimerLigne(ligneId).subscribe({

      next: () => {
        this.message = 'Ligne supprimée avec succès.';
        this.chargerLignes();
      },

      error: (err: any) => {
        console.error('Erreur suppression ligne', err);
        this.erreur = this.lireErreur(err, 'Impossible de supprimer cette ligne.');
        this.cdr.markForCheck();
      }
    });
  }

  // ---------- Validation d'une commande ----------

  onValiderCommande(): void {
    this.commandeService.validerToutesCommandes().subscribe({

      next: () => {
        this.message = 'Commande validée avec succès.';
        this.chargerLignes();
      },

      error: (err: any) => {
        console.error('Erreur validation commande', err);
        this.erreur = this.lireErreur(err, 'Impossible de valider cette commande.');
        this.cdr.markForCheck();
      }
    });
  }
}