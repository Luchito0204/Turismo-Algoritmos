package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento_historial")
public class MovimientoHistorial {
    public enum TipoMovimiento{
        CONFIRMACION, CANCELACION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "salidas_id", nullable = false)
    private Salidas salidas;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reserva_id")
    private Reserva reserva;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoMovimiento tipo;

    @Column(name = "secuencia", nullable = false)
    private Long secuencia;

    @Column(name = "detalle", nullable = false)
    private String detalle;


    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    public MovimientoHistorial() {
    }

    public MovimientoHistorial(Salidas salidas, Reserva reserva, TipoMovimiento tipo, Long secuencia, String detalle, LocalDateTime fechaHora) {
        this.salidas = salidas;
        this.reserva = reserva;
        this.tipo = tipo;
        this.secuencia = secuencia;
        this.detalle = detalle;
        this.fechaHora = fechaHora;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Salidas getSalidas() {
        return salidas;
    }

    public void setSalidas(Salidas salidas) {
        this.salidas = salidas;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public Long getSecuencia() {
        return secuencia;
    }

    public void setSecuencia(Long secuencia) {
        this.secuencia = secuencia;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
}
