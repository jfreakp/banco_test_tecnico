import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, FormsModule } from '@angular/forms';
import { MovimientoService } from '../../../core/services/movimiento.service';
import { CuentaService } from '../../../core/services/cuenta.service';
import { Movimiento, CrearMovimientoRequest } from '../../../core/models/movimiento.model';
import { Cuenta } from '../../../core/models/cuenta.model';

@Component({
  selector: 'app-movimientos-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './movimientos-page.component.html',
  styleUrl:    './movimientos-page.component.css'
})
export class MovimientosPageComponent implements OnInit {
  private svc       = inject(MovimientoService);
  private cuentaSvc = inject(CuentaService);
  private fb        = inject(FormBuilder);

  movimientos = signal<Movimiento[]>([]);
  cuentas     = signal<Cuenta[]>([]);
  modalOpen   = signal(false);
  saving      = signal(false);
  error       = signal('');
  formError   = signal('');
  success     = signal('');
  busqueda    = signal('');

  movimientosFiltrados = computed(() => {
    const q = this.busqueda().toLowerCase().trim();
    if (!q) return this.movimientos();
    return this.movimientos().filter(m =>
      m.numeroCuenta.toLowerCase().includes(q) ||
      m.tipoMovimiento.toLowerCase().includes(q)
    );
  });

  form = this.fb.group({
    numeroCuenta:   ['', Validators.required],
    tipoMovimiento: ['DEPOSITO', Validators.required],
    valor:          [0, [Validators.required, Validators.min(0.01)]]
  });

  ngOnInit() { this.cargar(); }

  cargar() {
    this.svc.listar().subscribe({
      next: data => this.movimientos.set(data),
      error: () => this.error.set('Error al cargar movimientos')
    });
    this.cuentaSvc.listar().subscribe({
      next: data => this.cuentas.set(data)
    });
  }

  abrirModal() {
    this.form.reset({ tipoMovimiento: 'DEPOSITO', valor: 0 });
    this.formError.set('');
    this.success.set('');
    this.modalOpen.set(true);
  }

  cerrarModal() { this.modalOpen.set(false); }

  guardar() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.formError.set('');
    this.svc.registrar(this.form.value as CrearMovimientoRequest).subscribe({
      next: () => {
        this.success.set('Movimiento registrado correctamente');
        this.saving.set(false);
        this.cargar();
        setTimeout(() => this.cerrarModal(), 1200);
      },
      error: e => {
        this.formError.set(e.error?.detail ?? 'Error al registrar');
        this.saving.set(false);
      }
    });
  }
}
