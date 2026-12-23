import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class Commande {
  private http = inject(HttpClient);
  
  private readonly apiCommandes = 'http://localhost:8085/api/commandes';
  private readonly apiLignes = 'http://localhost:8085/api/lignes';
  private readonly apiCategories = 'http://localhost:8085/api/categories';
  private readonly apiGrossistes = 'http://localhost:8085/api/grossistes';

  // Liste des grossistes (Correspond à GrossisteController -> @GetMapping("/liste"))
  getGrossistes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiGrossistes}/liste`);
  }

  // Liste des catégories (Correspond à CategoriController -> @GetMapping("/liste"))
  getCategories(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiCategories}/liste`);
  }

 // Créer une commande
  creerCommande(data: any): Observable<any> {
    return this.http.post(`${this.apiCommandes}/ajout`, data, { responseType: 'text' });
  }

  // Afficher les lignes des commandes en cours (Correspond à LigneCommandeControllers -> @GetMapping("/liste"))
  getLignesCommande(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiLignes}/liste`);
  }

  // Supprimer une ligne de commande (Correspond à LigneCommandeControllers -> @DeleteMapping("/supprimer/{lcid}"))
  supprimerLigne(ligneId: number): Observable<any> {
    return this.http.delete<any>(
      `${this.apiLignes}/supprimer/${ligneId}`
    );
  }

  // Valider toutes les commandes en cours
  validerToutesCommandes(): Observable<any> {
    return this.http.put<any>(`${this.apiCommandes}/valider`, {});
  }
}