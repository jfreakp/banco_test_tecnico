import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { MovimientoService } from './movimiento.service';
import { Movimiento } from '../models/movimiento.model';

describe('MovimientoService', () => {
  let service: MovimientoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [MovimientoService],
    });
    service = TestBed.inject(MovimientoService);
    http    = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('listar() hace GET /api/movimientos', () => {
    const mock: Movimiento[] = [
      { id: 1, fecha: new Date().toISOString(), tipoMovimiento: 'DEPOSITO',
        valor: 600, saldo: 700, numeroCuenta: '225487' }
    ];

    let resultado: Movimiento[] | undefined;
    service.listar().subscribe(data => resultado = data);

    const req = http.expectOne(r => r.url.includes('/movimientos') && r.method === 'GET');
    req.flush(mock);

    expect(resultado!.length).toBe(1);
    expect(resultado![0].tipoMovimiento).toBe('DEPOSITO');
  });

  it('registrar() hace POST /api/movimientos y retorna el movimiento', () => {
    const body = { numeroCuenta: '478758', tipoMovimiento: 'RETIRO' as const, valor: 575 };
    const mockResp: Movimiento = { id: 2, fecha: new Date().toISOString(),
      tipoMovimiento: 'RETIRO', valor: -575, saldo: 1425, numeroCuenta: '478758' };

    let resultado: Movimiento | undefined;
    service.registrar(body).subscribe(data => resultado = data);

    const req = http.expectOne(r => r.url.includes('/movimientos') && r.method === 'POST');
    expect(req.request.body.numeroCuenta).toBe('478758');
    req.flush(mockResp);

    expect(resultado!.tipoMovimiento).toBe('RETIRO');
    expect(resultado!.saldo).toBe(1425);
  });

  it('registrar() propaga error cuando la API falla', () => {
    const body = { numeroCuenta: '495878', tipoMovimiento: 'RETIRO' as const, valor: 50 };

    let errorMsg = '';
    service.registrar(body).subscribe({
      error: e => errorMsg = e.error.message
    });

    const req = http.expectOne(r => r.url.includes('/movimientos') && r.method === 'POST');
    req.flush({ message: 'Saldo no disponible' }, { status: 400, statusText: 'Bad Request' });

    expect(errorMsg).toBe('Saldo no disponible');
  });
});
