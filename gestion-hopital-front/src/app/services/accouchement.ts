import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root',
})
export class Accouchement {
  private apiUrl = 'http://localhost:6060/api/cpn';

  constructor(private http: HttpClient) {}

  // POST /api/cpn/accouchement
  enregistrer(req: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/accouchement`, req);
  }
  // PUT /api/cpn/accouchements/{idAccouch}
  modifier(idAccouch: number, req: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/accouchements/${idAccouch}`, req);
  }
  // GET /api/cpn/accouchements
  lister(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/accouchements`);
  }
  rechercher(motCle: string) {
  return this.http.get<any[]>(`${this.apiUrl}/accouchements/recherche`, {
    params: { motCle }
  });
}
detail(idAccouch: number) {
  return this.http.get<any>(`${this.apiUrl}/${idAccouch}`);
}
}
