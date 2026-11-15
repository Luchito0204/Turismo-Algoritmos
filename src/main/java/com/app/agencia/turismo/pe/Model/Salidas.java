package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "salidas")
public class Salidas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    Usuario usuario;

    @Column(name = "fecha_salida", nullable = false)
    private LocalDateTime fechaSalida;

    public Salidas(){
    }

    public Salidas(Long id, Usuario usuario, LocalDateTime fechaSalida) {
        this.id = id;
        this.usuario = usuario;
        this.fechaSalida = fechaSalida;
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

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }
}
