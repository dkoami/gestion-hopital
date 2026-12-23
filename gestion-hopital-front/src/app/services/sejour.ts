import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root',
})
export class Sejour {
  private http= inject(HttpClient)
  private apiUrl = 'http://localhost:6060/api/sejours';
  private apiUrls = 'http://localhost:6060/api/patients';

   ajouter(sejourRequete: any): Observable<any>{
    return this.http.post<any>(`${this.apiUrl}`, sejourRequete);
   }
    listerPatient(): Observable<any>{
    return this.http.get(`${this.apiUrls}`)
   }
   lister(): Observable<any>{
    return this.http.get(`${this.apiUrl}/liste`)
  }
  terminerSejour(sid: number): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/${sid}/terminer`, {});
  }
  afficherDetailsPatientHospitalise(sid: number): Observable<any> {
  return this.http.get<any>(`${this.apiUrl}/${sid}`);
}
 annulerSejour(sid: number): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/${sid}/annuler`, {});
  }
}
