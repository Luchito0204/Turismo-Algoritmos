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

    @ManyToOne
    @JoinColumn(name = "reserva_id")
    Reserva reserva;

    public Usuario() {
    }

    public Usuario(Long id, String nombre, Reserva reserva) {
        this.id = id;
        this.nombre = nombre;
        this.reserva = reserva;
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

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }
}
