package clases;

import java.time.LocalDate;
import enums.EstadoUsuario;
import enums.Rol;

public class Usuario {

    private int id;
    private String nombre;
    private String apellido;
    private String email;
    private String contrasena;
    private LocalDate fechaAlta;
    private EstadoUsuario estado;
    private Rol rol;

    public Usuario(int id, String nombre, String apellido, String email,
                   String contrasena, LocalDate fechaAlta, 
                   EstadoUsuario estado, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.contrasena = contrasena;
        this.fechaAlta = fechaAlta;
        this.estado = estado;
        this.rol = rol;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public void activar() {
        this.estado = EstadoUsuario.ACTIVO;
    }

    public void desactivar() {
        this.estado = EstadoUsuario.INACTIVO;
    }

    @Override
    public String toString() {
        return "ID: " + id +
               " | Nombre: " + nombre + " " + apellido +
               " | Email: " + email +
               " | Fecha de alta: " + fechaAlta +
               " | Estado: " + estado +
               " | Rol: " + rol;
    }
}