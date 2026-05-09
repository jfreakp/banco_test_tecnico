import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EstadoCuenta } from '../models/reporte.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/reportes`;

  estadoCuenta(clienteId: string, desde: string, hasta: string): Observable<EstadoCuenta[]> {
    const params = new HttpParams()
      .set('clienteId', clienteId)
      .set('desde', desde)
      .set('hasta', hasta);
    return this.http.get<EstadoCuenta[]>(`${this.base}/estado-cuenta`, { params });
  }

  descargarPdf(clienteId: string, desde: string, hasta: string): Observable<Blob> {
    const params = new HttpParams()
      .set('clienteId', clienteId)
      .set('desde', desde)
      .set('hasta', hasta);
    return this.http.get(`${this.base}/estado-cuenta/pdf`, { params, responseType: 'blob' });
  }

  descargarBase64(clienteId: string, desde: string, hasta: string): Observable<{ base64: string }> {
    const params = new HttpParams()
      .set('clienteId', clienteId)
      .set('desde', desde)
      .set('hasta', hasta);
    return this.http.get<{ base64: string }>(`${this.base}/estado-cuenta/base64`, { params });
  }
}
