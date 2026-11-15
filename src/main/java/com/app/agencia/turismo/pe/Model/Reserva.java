package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "experiencias_id")
    Experiencias experiencias;

    @ManyToOne
    @JoinColumn(name = "salidas_id")
    Salidas salidas;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva;

    public Reserva() {
    }

    public Reserva(Long id, Usuario usuario, Experiencias experiencias, Salidas salidas, LocalDateTime fechaReserva) {
        this.id = id;
        this.usuario = usuario;
        this.experiencias = experiencias;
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

    public Experiencias getExperiencias() {
        return experiencias;
    }

    public void setExperiencias(Experiencias experiencias) {
        this.experiencias = experiencias;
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
