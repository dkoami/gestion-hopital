import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class Maternite {
  private apiUrl = 'http://localhost:6060/api/cpn';

  constructor(private http: HttpClient) {}

  creerCpn(pid: string, cpnReq: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/${pid}`, cpnReq);
  }
  rechercher(motCle: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/recherche`, { params: { motCle } });
  }
  getAll(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/liste`);
  }

  getByPatient(pid: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/patients/${pid}`);
  }

  update(idCpn: number, cpn: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${idCpn}`, cpn);
  }

  delete(idCpn: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${idCpn}`);
  }
}