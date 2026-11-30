package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {

    public enum EstadoReserva {
        ACTIVA, CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne (optional = false)
    @JoinColumn(name = "estado", nullable = false)
    private EstadoReserva estado;

    @ManyToOne (optional = false)
    @JoinColumn(name = "salidas_id", nullable = false)
    private Salidas salidas;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva;

    public Reserva() {
    }

    public Reserva(Usuario usuario, EstadoReserva estado, Salidas salidas, LocalDateTime fechaReserva) {
        this.usuario = usuario;
        this.estado = estado;
        this.salidas = salidas;
        this.fechaReserva = fechaReserva;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public Salidas getSalidas() {
        return salidas;
    }

    public void setSalidas(Salidas salidas) {
        this.salidas = salidas;
    }

    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }
}
