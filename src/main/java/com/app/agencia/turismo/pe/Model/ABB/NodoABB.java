package com.app.agencia.turismo.pe.Model.ABB;
import com.app.agencia.turismo.pe.Model.Salidas;

public class NodoABB {
    private Long clave;
    private Salidas salidas;
    private NodoABB izquierdo;
    private NodoABB derecho;

    public NodoABB(Salidas salidas){
        this.clave = salidas.getId();
        this.salidas = salidas;
        this.izquierdo = null;
        this.derecho = null;
    }

    public Long getClave(){
        return clave;
    }
    public void setClave(Long clave){
        this.clave = clave;
    }

    public Salidas getSalidas(){
        return salidas;
    }
    public void setSalidas(Salidas salidas){
        this.salidas = salidas;
        this.clave = salidas.getId();
    }

    public NodoABB getIzquierdo() {
        return izquierdo;
    }

    public void setIzquierdo(NodoABB izquierdo){
        this.izquierdo = izquierdo;
    }

    public NodoABB getDerecho(){
        return derecho;
    }

    public void setDerecho(NodoABB derecho){
        this.derecho = derecho;
    }

}
