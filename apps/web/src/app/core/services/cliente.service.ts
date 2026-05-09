import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cliente, CrearClienteRequest } from '../models/cliente.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/clientes`;

  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.base);
  }

  obtener(clienteId: string): Observable<Cliente> {
    return this.http.get<Cliente>(`${this.base}/${clienteId}`);
  }

  crear(req: CrearClienteRequest): Observable<Cliente> {
    return this.http.post<Cliente>(this.base, req);
  }

  actualizar(clienteId: string, req: Partial<CrearClienteRequest>): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.base}/${clienteId}`, req);
  }

  eliminar(clienteId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${clienteId}`);
  }
}
