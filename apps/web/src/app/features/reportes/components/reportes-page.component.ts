import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ReporteService } from '../../../core/services/reporte.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { EstadoCuenta } from '../../../core/models/reporte.model';
import { Cliente } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-reportes-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './reportes-page.component.html',
  styleUrl:    './reportes-page.component.css'
})
export class ReportesPageComponent {
  private svc        = inject(ReporteService);
  private clienteSvc = inject(ClienteService);
  private fb         = inject(FormBuilder);

  clientes    = signal<Cliente[]>([]);
  resultados  = signal<EstadoCuenta[]>([]);
  loading     = signal(false);
  descargando    = signal(false);
  descargandoB64 = signal(false);
  formatoDescarga: 'pdf' | 'json' | 'base64' = 'pdf';
  error       = signal('');
  consultado  = signal(false);

  form = this.fb.group({
    clienteId: ['', Validators.required],
    desde:     ['', Validators.required],
    hasta:     ['', Validators.required]
  });

  constructor() {
    this.clienteSvc.listar().subscribe({ next: data => this.clientes.set(data) });
    const hoy   = new Date();
    const inicio = new Date(hoy.getFullYear(), hoy.getMonth() - 1, hoy.getDate());
    this.form.patchValue({
      desde: inicio.toISOString().split('T')[0],
      hasta: hoy.toISOString().split('T')[0]
    });
  }

  descargar() {
    if (this.formatoDescarga === 'pdf')    this.descargarPdf();
    if (this.formatoDescarga === 'json')   this.descargarJson();
    if (this.formatoDescarga === 'base64') this.descargarBase64();
  }

  descargarJson() {
    const blob = new Blob([JSON.stringify(this.resultados(), null, 2)], { type: 'application/json' });
    const url  = URL.createObjectURL(blob);
    const a    = document.createElement('a');
    a.href     = url;
    a.download = 'estado-cuenta.json';
    a.click();
    URL.revokeObjectURL(url);
  }

  descargarBase64() {
    if (this.form.invalid) return;
    this.descargandoB64.set(true);
    const { clienteId, desde, hasta } = this.form.value;
    this.svc.descargarBase64(clienteId!, desde!, hasta!).subscribe({
      next: res => {
        const blob = new Blob([res.base64], { type: 'text/plain' });
        const url  = URL.createObjectURL(blob);
        const a    = document.createElement('a');
        a.href     = url;
        a.download = 'estado-cuenta.b64.txt';
        a.click();
        URL.revokeObjectURL(url);
        this.descargandoB64.set(false);
      },
      error: () => {
        this.error.set('Error al generar Base64');
        this.descargandoB64.set(false);
      }
    });
  }

  descargarPdf() {
    if (this.form.invalid) return;
    this.descargando.set(true);
    const { clienteId, desde, hasta } = this.form.value;
    this.svc.descargarPdf(clienteId!, desde!, hasta!).subscribe({
      next: blob => {
        const url = URL.createObjectURL(blob);
        const a   = document.createElement('a');
        a.href     = url;
        a.download = 'estado-cuenta.pdf';
        a.click();
        URL.revokeObjectURL(url);
        this.descargando.set(false);
      },
      error: () => {
        this.error.set('Error al generar PDF');
        this.descargando.set(false);
      }
    });
  }

  consultar() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    this.error.set('');
    const { clienteId, desde, hasta } = this.form.value;
    this.svc.estadoCuenta(clienteId!, desde!, hasta!).subscribe({
      next: data => {
        this.resultados.set(data);
        this.consultado.set(true);
        this.loading.set(false);
      },
      error: e => {
        this.error.set(e.error?.detail ?? 'Error al consultar');
        this.loading.set(false);
      }
    });
  }
}
