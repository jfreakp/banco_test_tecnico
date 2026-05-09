import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Movimiento, CrearMovimientoRequest } from '../models/movimiento.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class MovimientoService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/movimientos`;

  listar(): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(this.base);
  }

  porCuenta(numeroCuenta: string): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(`${this.base}/cuenta/${numeroCuenta}`);
  }

  registrar(req: CrearMovimientoRequest): Observable<Movimiento> {
    return this.http.post<Movimiento>(this.base, req);
  }
}
