import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Produit } from '../../services/produit';
import { Article } from '../../services/article';

@Component({
  selector: 'app-vente',
  imports: [FormsModule],
  templateUrl: './vente.html',
  styleUrl: './vente.css',
})
export class Vente implements OnInit {
  private cdr = inject(ChangeDetectorRef);

  panierArticles: any[] = [];
  produits: any[] = [];
  recherche = '';
  pageCourante = 1;
  taillePage = 5;

  constructor(private produitService: Produit, private articleService: Article) {}

  ngOnInit(): void {
    this.listerProduit();
    this.chargerPanier();
  }

  listerProduit() {
    this.produitService.listerProduit().subscribe({
      next: (data: any) => {
        this.produits = data;
        
        this.cdr.markForCheck();
      },
      error: (err: any) => {
        console.error("erreur lors de l'affichage des produits", err);
      }
    });
  }

  // Liste filtrée par la recherche
  get produitsFiltres() {
    const mot = this.recherche.toLowerCase().trim();
    if (!mot) return this.produits;
    return this.produits.filter(p =>
      p.nomMed.toLowerCase().includes(mot) ||
      p.categori?.libCateg.toLowerCase().includes(mot)
    );
  }

  // Nombre total de pages
  get totalPages() {
    return Math.max(1, Math.ceil(this.produitsFiltres.length / this.taillePage));
  }

  // Les 5 produits de la page courante
  get produitsPage() {
    const debut = (this.pageCourante - 1) * this.taillePage;
    return this.produitsFiltres.slice(debut, debut + this.taillePage);
  }

  // Numéros de pages pour les boutons
  get pages() {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  allerAPage(n: number) {
    if (n >= 1 && n <= this.totalPages) {
      this.pageCourante = n;
    }
  }

  // À appeler quand la recherche change
  surRecherche() {
    this.pageCourante = 1;
  }
  supprimer(p: any) {
  console.log('Produit à supprimer :', p);

  if (p.prid == null) {
    console.error('Identifiant du produit introuvable :', p);
    alert("Impossible de supprimer : l'identifiant du produit est absent.");
    return;
  }

  if (!confirm(`Supprimer "${p.nomMed}" ?`)) {
    return;
  }

  this.produitService.supprimerProduit(p.prid).subscribe({
    next: () => {
      this.produits = this.produits.filter(
        x => x.prid !== p.prid
      );

      this.pageCourante = Math.min(
        this.pageCourante,
        this.totalPages
      );

      this.cdr.markForCheck();
      alert('Produit supprimé avec succès.');
    },
    error: (err: any) => {
      console.error('Erreur de suppression :', err);
      alert('Erreur lors de la suppression du produit.');
    }
  });
}
ajoutPanier(formValue: { prid: number, qte: number }) {
  if (!formValue.prid || !formValue.qte || formValue.qte <= 0) {
    alert("Veuillez sélectionner un produit et saisir une quantité valide.");
    return;
  }

  const article = {
    produit: {
      prid: Number(formValue.prid)
    },
    qte: Number(formValue.qte)
  };

  console.log("Article envoyé :", article);

  this.articleService.ajoutArticle(article).subscribe({
    next: (data: any) => {
      this.chargerPanier();
      this.listerProduit();
      alert("Produit ajouté au panier avec succès !");
      console.log("Article ajouté :", data);
    },
    error: (err: any) => {
      console.error("Erreur lors de l'ajout au panier :", err);
      const message = err.error?.message || "Une erreur est survenue lors de l'ajout au panier.";
      alert(message);
    }
  });
}

chargerPanier() {
    this.articleService.getPanier().subscribe({
      next: (data: any[]) => {
        this.panierArticles = data;
        console.log(data)
        this.cdr.markForCheck();
      },
      error: (err: any) => {
        console.error("Erreur lors du chargement du panier :", err);
      }
    });
  }
  supprimerDuPanier(aid: number) {
  if (!confirm("Voulez-vous vraiment supprimer cet article du panier ?")) {
    return;
  }

  this.articleService.supprimerDuPanier(aid).subscribe({
    next: () => {
      console.log("Article supprimé du panier avec succès");
      this.chargerPanier(); // Recharge le panier pour mettre à jour l'affichage
    },
    error: (err: any) => {
      console.error("Erreur lors de la suppression de l'article :", err);
      alert(err.error?.message || "Erreur lors de la suppression de l'article.");
    }
  });
}
}