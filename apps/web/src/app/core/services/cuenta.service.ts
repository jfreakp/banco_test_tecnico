import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cuenta, CrearCuentaRequest } from '../models/cuenta.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class CuentaService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/cuentas`;

  listar(): Observable<Cuenta[]> {
    return this.http.get<Cuenta[]>(this.base);
  }

  obtener(numeroCuenta: string): Observable<Cuenta> {
    return this.http.get<Cuenta>(`${this.base}/${numeroCuenta}`);
  }

  crear(req: CrearCuentaRequest): Observable<Cuenta> {
    return this.http.post<Cuenta>(this.base, req);
  }

  eliminar(numeroCuenta: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${numeroCuenta}`);
  }
}
