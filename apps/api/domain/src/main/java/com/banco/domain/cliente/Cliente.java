package com.banco.domain.cliente;

public class Cliente {

    private String clienteId;
    private String nombre;
    private String genero;
    private int edad;
    private String identificacion;
    private String direccion;
    private String telefono;
    private String contrasena;
    private boolean estado;

    private Cliente() {}

    public static Cliente crear(String clienteId, String nombre, String genero, int edad,
                                String identificacion, String direccion, String telefono,
                                String contrasena) {
        if (clienteId == null || clienteId.isBlank()) throw new IllegalArgumentException("clienteId requerido");
        if (nombre     == null || nombre.isBlank())    throw new IllegalArgumentException("nombre requerido");
        Cliente c = new Cliente();
        c.clienteId      = clienteId;
        c.nombre         = nombre;
        c.genero         = genero;
        c.edad           = edad;
        c.identificacion = identificacion;
        c.direccion      = direccion;
        c.telefono       = telefono;
        c.contrasena     = contrasena;
        c.estado         = true;
        return c;
    }

    public void actualizar(String nombre, String genero, int edad,
                           String identificacion, String direccion, String telefono) {
        this.nombre         = nombre;
        this.genero         = genero;
        this.edad           = edad;
        this.identificacion = identificacion;
        this.direccion      = direccion;
        this.telefono       = telefono;
    }

    public void desactivar() { this.estado = false; }
    public void activar()    { this.estado = true; }

    public String  getClienteId()      { return clienteId; }
    public String  getNombre()         { return nombre; }
    public String  getGenero()         { return genero; }
    public int     getEdad()           { return edad; }
    public String  getIdentificacion() { return identificacion; }
    public String  getDireccion()      { return direccion; }
    public String  getTelefono()       { return telefono; }
    public String  getContrasena()     { return contrasena; }
    public boolean isEstado()          { return estado; }
}
