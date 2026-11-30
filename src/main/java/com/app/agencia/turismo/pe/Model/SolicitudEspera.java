package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitud_espera")
public class SolicitudEspera {
    public enum EstadoSolicitud {
        PENDIENTE, ATENDIDA, CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "salidas_id", nullable = false)
    private Salidas salidas;

    @Column(name="secuencia", nullable = false)
    private Long secuencia;

     @Enumerated(EnumType.STRING)
    private EstadoSolicitud estado;

     @Column (name="fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    public SolicitudEspera() {
    }

    public SolicitudEspera(Usuario usuario, Salidas salidas, Long secuencia, EstadoSolicitud estado, LocalDateTime fechaSolicitud) {
        this.usuario = usuario;
        this.salidas = salidas;
        this.secuencia = secuencia;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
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

    public Salidas getSalidas() {
        return salidas;
    }

    public void setSalidas(Salidas salidas) {
        this.salidas = salidas;
    }

    public Long getSecuencia() {
        return secuencia;
    }

    public void setSecuencia(Long secuencia) {
        this.secuencia = secuencia;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }
}
