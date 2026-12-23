import { Component, OnInit } from '@angular/core';
import { Category } from '../../services/category';
import { Produit } from '../../services/produit';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-ajout-produit',
  imports: [CommonModule,
    FormsModule],
  templateUrl: './ajout-produit.html',
  styleUrl: './ajout-produit.css',
})
export class AjoutProduit implements OnInit{

categories: any[] = [];

 constructor(private produitService: Produit,private categorieService: Category) {}

  ngOnInit(): void {
    this.listerCategory()
  }

ajout(formValue:any){
  const produit = {
    nomMed: formValue.nomMed,
    prix: formValue.prix,
    qte: formValue.qte,
    categori: { caid: formValue.idCateg }
  };
  this.produitService.ajoutProduit(produit).subscribe({
    next:(data:any)=>{
      alert("produit ajouter avec succes");
      console.log("ajout réussi", data)
    },
    error:(err:any)=>{
      alert("erreur lors de l'ajout");
      console.error("une erreur est survenu lors de l'ajout:",err)
    }
  })
}

listerCategory(){
  this.categorieService.getCategories().subscribe({
    next:(data:any) =>{
     this.categories= data;
     console.log('Catégories chargées :', this.categories);
    },
    error:(err:any)=>{
      console.log("erreur lors du chargement des produits",err)
    }
  }
  );
}
}
