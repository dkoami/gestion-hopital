import { Component } from '@angular/core';
import { Category } from '../../services/category';
import { Produit } from '../../services/produit';
import { FormsModule, NgForm } from '@angular/forms';

@Component({
  selector: 'app-ajout-category',
  imports: [FormsModule],
  templateUrl: './ajout-category.html',
  styleUrl: './ajout-category.css',
})
export class AjoutCategory {

  constructor(private categoryService: Category, private produitService: Produit){}

  ajout(form:NgForm):void{
    if(form.invalid){
      return
    }
    const formValue= form.value;
    const category = {
      libCateg: formValue.libCateg
    }

    this.categoryService. ajoutCategory(category).subscribe(
      {
        next:(data:any)=>{
          alert('ajout category effectué avec succes');
          console.log("ajout effectué avec succes", data)
        },
        error:(err:any)=>{
         console.error("erreur lors de l'ajout e category", err);
                   
        }
      }
    )
  }
}
