import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'clientes', pathMatch: 'full' },
  {
    path: 'clientes',
    loadComponent: () => import('./features/clientes/components/clientes-page.component')
      .then(m => m.ClientesPageComponent)
  },
  {
    path: 'cuentas',
    loadComponent: () => import('./features/cuentas/components/cuentas-page.component')
      .then(m => m.CuentasPageComponent)
  },
  {
    path: 'movimientos',
    loadComponent: () => import('./features/movimientos/components/movimientos-page.component')
      .then(m => m.MovimientosPageComponent)
  },
  {
    path: 'reportes',
    loadComponent: () => import('./features/reportes/components/reportes-page.component')
      .then(m => m.ReportesPageComponent)
  },
  { path: '**', redirectTo: 'clientes' }
];
