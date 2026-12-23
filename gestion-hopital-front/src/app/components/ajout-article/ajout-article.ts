import { Component, OnInit } from '@angular/core';
import { Article } from '../../services/article';

@Component({
  selector: 'app-ajout-article',
  imports: [],
  templateUrl: './ajout-article.html',
  styleUrl: './ajout-article.css',
})
export class AjoutArticle implements OnInit{

  constructor(private articleService: Article){

  }
  ngOnInit(): void {
  }
  ajoutPanier(formValue: any) {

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

      alert("Produit ajouté au panier avec succès !");

      console.log("Article ajouté :", data);

    },

    error: (err: any) => {

      console.error("Erreur lors de l'ajout au panier :", err);

      const message = err.error?.message ||
        "Une erreur est survenue lors de l'ajout au panier.";

      alert(message);
    }

  });
}
}
