package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "salidas")
public class Salidas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "experiencias_id", nullable = false)
    private Experiencias experiencias;

    @Column(name = "fecha_salida", nullable = false)
    private LocalDateTime fechaSalida;

    @Column(name= "cupo_maximo", nullable = false)
    private Integer cupoMaximo;

    @Column(name = "cupo_ocupado", nullable = false)
    private Integer cupoOcupado=0;

    public Salidas(Experiencias experiencia, LocalDateTime fechaSalida, Integer cupoMaximo){
    }

    public Salidas(Experiencias experiencias, LocalDateTime fechaSalida, Integer cupoMaximo, Integer cupoOcupado) {
        this.experiencias = experiencias;
        this.fechaSalida = fechaSalida;
        this.cupoMaximo = cupoMaximo;
        this.cupoOcupado = cupoOcupado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Experiencias getExperiencias() {
        return experiencias;
    }

    public void setExperiencias(Experiencias experiencias) {
        this.experiencias = experiencias;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public Integer getCupoMaximo() {
        return cupoMaximo;
    }

    public void setCupoMaximo(Integer cupoMaximo) {
        this.cupoMaximo = cupoMaximo;
    }

    public Integer getCupoOcupado() {
        return cupoOcupado;
    }

    public void setCupoOcupado(Integer cupoOcupado) {
        this.cupoOcupado = cupoOcupado;
    }
}
