import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ClienteService } from './cliente.service';
import { Cliente } from '../models/cliente.model';

describe('ClienteService', () => {
  let service: ClienteService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ClienteService],
    });
    service  = TestBed.inject(ClienteService);
    http     = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('listar() hace GET /api/clientes y retorna lista', () => {
    const mockClientes: Cliente[] = [
      { clienteId: 'CLI001', nombre: 'José Lema', genero: 'Masculino', edad: 35,
        identificacion: '1234567890', direccion: 'Otavalo', telefono: '098254785',
        contrasena: '1234', estado: true }
    ];

    let resultado: Cliente[] | undefined;
    service.listar().subscribe(data => resultado = data);

    const req = http.expectOne(r => r.url.includes('/clientes') && r.method === 'GET');
    req.flush(mockClientes);

    expect(resultado).toEqual(mockClientes);
    expect(resultado!.length).toBe(1);
    expect(resultado![0].clienteId).toBe('CLI001');
  });

  it('crear() hace POST /api/clientes con el body correcto', () => {
    const nuevo = {
      clienteId: 'CLI010', nombre: 'Ana', genero: 'Femenino', edad: 25,
      identificacion: '9999', direccion: 'Quito', telefono: '099', contrasena: 'pass'
    };
    const mockRespuesta: Cliente = { ...nuevo, estado: true };

    let resultado: Cliente | undefined;
    service.crear(nuevo).subscribe(data => resultado = data);

    const req = http.expectOne(r => r.url.includes('/clientes') && r.method === 'POST');
    expect(req.request.body).toEqual(nuevo);
    req.flush(mockRespuesta);

    expect(resultado!.clienteId).toBe('CLI010');
    expect(resultado!.estado).toBe(true);
  });

  it('eliminar() hace DELETE /api/clientes/:id', () => {
    let completado = false;
    service.eliminar('CLI001').subscribe(() => completado = true);

    const req = http.expectOne(r => r.url.includes('/clientes/CLI001') && r.method === 'DELETE');
    req.flush(null);

    expect(completado).toBe(true);
  });
});
