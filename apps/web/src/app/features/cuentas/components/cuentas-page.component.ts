import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, FormsModule } from '@angular/forms';
import { CuentaService } from '../../../core/services/cuenta.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { Cuenta, CrearCuentaRequest } from '../../../core/models/cuenta.model';
import { Cliente } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-cuentas-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './cuentas-page.component.html',
  styleUrl:    './cuentas-page.component.css'
})
export class CuentasPageComponent implements OnInit {
  private svc       = inject(CuentaService);
  private clienteSvc= inject(ClienteService);
  private fb        = inject(FormBuilder);

  cuentas   = signal<Cuenta[]>([]);
  clientes  = signal<Cliente[]>([]);
  modalOpen = signal(false);
  saving    = signal(false);
  error     = signal('');
  formError = signal('');
  busqueda  = signal('');

  cuentasFiltradas = computed(() => {
    const q = this.busqueda().toLowerCase().trim();
    if (!q) return this.cuentas();
    return this.cuentas().filter(c =>
      c.numeroCuenta.toLowerCase().includes(q) ||
      c.clienteId.toLowerCase().includes(q) ||
      c.tipoCuenta.toLowerCase().includes(q)
    );
  });

  form = this.fb.group({
    numeroCuenta: ['', Validators.required],
    tipoCuenta:   ['AHORRO', Validators.required],
    saldoInicial: [0, [Validators.required, Validators.min(0)]],
    clienteId:    ['', Validators.required]
  });

  ngOnInit() { this.cargar(); }

  cargar() {
    this.svc.listar().subscribe({
      next: data => this.cuentas.set(data),
      error: () => this.error.set('Error al cargar cuentas')
    });
    this.clienteSvc.listar().subscribe({
      next: data => this.clientes.set(data)
    });
  }

  abrirModal() {
    this.form.reset({ tipoCuenta: 'AHORRO', saldoInicial: 0 });
    this.formError.set('');
    this.modalOpen.set(true);
  }

  cerrarModal() { this.modalOpen.set(false); }

  guardar() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.svc.crear(this.form.value as CrearCuentaRequest).subscribe({
      next: () => { this.cerrarModal(); this.cargar(); this.saving.set(false); },
      error: e  => { this.formError.set(e.error?.detail ?? 'Error al crear cuenta'); this.saving.set(false); }
    });
  }

  eliminar(numeroCuenta: string) {
    if (!confirm(`¿Eliminar cuenta ${numeroCuenta}?`)) return;
    this.svc.eliminar(numeroCuenta).subscribe({
      next: () => this.cargar(),
      error: e  => { this.error.set(e.error?.detail ?? 'Error al eliminar'); }
    });
  }
}
