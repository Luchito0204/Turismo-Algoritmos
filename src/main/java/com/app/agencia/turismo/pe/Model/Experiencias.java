package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "experiencias")
public class Experiencias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @OneToMany(mappedBy = "experiencia")
    private List<Salidas> salidas = new ArrayList<>();

    public Experiencias(){
    }

    public Experiencias(String nombre){
        this.nombre = nombre;
    }

    public Experiencias(Long id, String nombre, List<Salidas> salidas) {
        this.id = id;
        this.nombre = nombre;
        this.salidas = salidas != null ? salidas : new ArrayList<>();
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

    public List<Salidas> getSalidas() {
        return salidas;
    }

    public void setSalidas(List<Salidas> salidas) {
        this.salidas = salidas;
    }
}
