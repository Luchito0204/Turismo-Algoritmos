package com.app.agencia.turismo.pe.Model;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "experiencias")
public class Experiencias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;

    @OneToMany(mappedBy = "experiencia")
    private List<Salidas> salidas;

    public Experiencias(Long id, String nombre, List<Salidas> salidas) {
        this.id = id;
        this.nombre = nombre;
        this.salidas = salidas;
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
