import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class Conjoint {
 private readonly baseUrl ='http://localhost:6060/api/cpn';

  constructor(private http: HttpClient) {}

  enregistrer(idCpn: number, request: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/conjoint/${idCpn}`, request);
  }
  listerConjoints() {
    return this.http.get<any[]>(`${this.baseUrl}/conjoint`);
  }
 modifier(idConj: number, request: any): Observable<any> {
  return this.http.put<any>(
    `${this.baseUrl}/conjoint/${idConj}`,
    request
  );
}

afficherConjoint(idCpn: number): Observable<any> {
  return this.http.get<any>(
    `${this.baseUrl}/conjoint/${idCpn}`
  );
}
afficherConjointParCpn(idCpn: number): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/conjoint/cpn/${idCpn}`);
  }
rechercher(motCle: string): Observable<any[]> {
  return this.http.get<any[]>(`${this.baseUrl}/conjoints/recherche`, {
    params: { motCle },
  });
}
}
