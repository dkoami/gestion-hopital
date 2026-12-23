import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root',
})
export class Produit {
   private apiUrl = 'http://localhost:8085/api/produits'; // à adapter

  constructor(private http: HttpClient) {}

  ajoutProduit(produit: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/ajout`, produit);
  }
  listerProduit(): Observable<any> {
    return this.http.get(`${this.apiUrl}/liste`);
  }
supprimerProduit(prid: number) {
  return this.http.delete<void>(`${this.apiUrl}/${prid}`);
}
}
