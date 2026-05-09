import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, FormsModule } from '@angular/forms';
import { ClienteService } from '../../../core/services/cliente.service';
import { Cliente, CrearClienteRequest } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-clientes-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './clientes-page.component.html',
  styleUrl:    './clientes-page.component.css'
})
export class ClientesPageComponent implements OnInit {
  private svc = inject(ClienteService);
  private fb  = inject(FormBuilder);

  clientes  = signal<Cliente[]>([]);
  modalOpen = signal(false);
  editando  = signal<Cliente | null>(null);
  saving    = signal(false);
  error     = signal('');
  formError = signal('');
  busqueda  = signal('');

  clientesFiltrados = computed(() => {
    const q = this.busqueda().toLowerCase().trim();
    if (!q) return this.clientes();
    return this.clientes().filter(c =>
      c.nombre.toLowerCase().includes(q) ||
      c.clienteId.toLowerCase().includes(q) ||
      (c.identificacion ?? '').toLowerCase().includes(q)
    );
  });

  form = this.fb.group({
    nombre:        ['', Validators.required],
    genero:        [''],
    edad:          [0],
    identificacion:[''],
    direccion:     [''],
    telefono:      [''],
    contrasena:    ['']
  });

  ngOnInit() { this.cargar(); }

  cargar() {
    this.svc.listar().subscribe({
      next: data => this.clientes.set(data),
      error: () => this.error.set('Error al cargar clientes')
    });
  }

  abrirModal() {
    this.editando.set(null);
    this.form.reset({ edad: 0 });
    this.form.get('contrasena')?.setValidators(Validators.required);
    this.form.get('contrasena')?.updateValueAndValidity();
    this.formError.set('');
    this.modalOpen.set(true);
  }

  editar(c: Cliente) {
    this.editando.set(c);
    this.form.patchValue(c);
    this.form.get('contrasena')?.clearValidators();
    this.form.get('contrasena')?.updateValueAndValidity();
    this.formError.set('');
    this.modalOpen.set(true);
  }

  cerrarModal() { this.modalOpen.set(false); }

  guardar() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.formError.set('');

    const v = this.form.getRawValue();

    if (this.editando()) {
      this.svc.actualizar(this.editando()!.clienteId, v as Partial<CrearClienteRequest>).subscribe({
        next: () => { this.cerrarModal(); this.cargar(); this.saving.set(false); },
        error: e  => { this.formError.set(e.error?.detail ?? 'Error al actualizar'); this.saving.set(false); }
      });
    } else {
      this.svc.crear(v as CrearClienteRequest).subscribe({
        next: () => { this.cerrarModal(); this.cargar(); this.saving.set(false); },
        error: e  => { this.formError.set(e.error?.detail ?? 'Error al crear'); this.saving.set(false); }
      });
    }
  }

  eliminar(id: string) {
    if (!confirm(`¿Eliminar cliente ${id}?`)) return;
    this.svc.eliminar(id).subscribe({
      next: () => this.cargar(),
      error: e  => this.error.set(e.error?.detail ?? 'Error al eliminar')
    });
  }
}
