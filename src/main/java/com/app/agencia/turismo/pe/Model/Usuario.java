package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;

@Table(name = "usuario")
@Entity
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "Nombre", nullable = false)
    private String nombre;

    @Column (name = "Apellido", nullable = false)
    private String apellido;

    public Usuario() {
    }

    public Usuario(String nombre, Reserva reserva) {
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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
}
