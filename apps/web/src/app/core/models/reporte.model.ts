import { Movimiento } from './movimiento.model';

export interface EstadoCuenta {
  fecha: string;
  clienteNombre: string;
  numeroCuenta: string;
  tipoCuenta: string;
  saldoInicial: number;
  estado: boolean;
  movimientos: Movimiento[];
  totalDebitos: number;
  totalCreditos: number;
  saldoDisponible: number;
}
