import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root',
})
export class Article {
  private http= inject(HttpClient)
   private apiUrl = 'http://localhost:8085/api/articles';

   ajoutArticle(articleRequete: any):Observable<any>{
    return this.http.post<any>(`${this.apiUrl}/ajout`, articleRequete,{withCredentials: true});
   }
   getPanier(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/panier`,{withCredentials: true});
  }
  supprimerDuPanier(aid: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/panier/${aid}`, { withCredentials: true });
  }
}
