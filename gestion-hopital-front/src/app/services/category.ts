import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root',
})
export class Category {
  private apiUrl = 'http://localhost:8085/api/categories'; // à adapter

  constructor(private http: HttpClient) {}

  getCategories(): Observable<any> {
    return this.http.get(`${this.apiUrl}/liste`);
  }
  ajoutCategory(category:any): Observable<any> {
    return this.http.post(`${this.apiUrl}/ajout`, category);
  }
}
