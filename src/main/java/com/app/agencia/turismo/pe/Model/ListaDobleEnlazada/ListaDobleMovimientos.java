package com.app.agencia.turismo.pe.Model.ListaDobleEnlazada;
import com.app.agencia.turismo.pe.Model.MovimientoHistorial;
import org.hibernate.annotations.Temporal;

import java.util.ArrayList;
import java.util.List;

public class ListaDobleMovimientos {

    private final class NodoDoble{
        private final MovimientoHistorial movimiento;
        private NodoDoble anterior;
        private NodoDoble siguiente;

        private NodoDoble (MovimientoHistorial movimiento){
            this.movimiento = movimiento;
            this.anterior = null;
            this.siguiente = null;
        }
    }

    private NodoDoble cabeza;
    private NodoDoble cola;
    private int tamanio;

    public ListaDobleMovimientos(){
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

    public void agregarMovimiento(MovimientoHistorial movimiento){
        if(movimiento == null){
            throw new IllegalStateException("El movimiento no puede ser nulo");
        }

        NodoDoble nuevo = new NodoDoble(movimiento);
        if(estaVacia()){
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.anterior = cola;
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamanio++;
    }

    public List<MovimientoHistorial> listarMasRecientesPrimero(){
        List<MovimientoHistorial> resultado = new ArrayList<>(tamanio);

        NodoDoble actual = cola;
        while (actual != null){
            resultado.add(actual.movimiento);
            actual = actual.anterior;
        }
        return resultado;
    }

    public List<MovimientoHistorial> listarCronologico(){
        List<MovimientoHistorial> resultado = new ArrayList<>(tamanio);
        NodoDoble actual = cabeza;
        while(actual != null){
            resultado.add(actual.movimiento);
            actual = actual.siguiente;
        }
        return resultado;
    }

    public List<MovimientoHistorial> listarPorSalida(Long salidaId, boolean recientePrimero){
        List<MovimientoHistorial> resultado = new ArrayList<>();
        if(salidaId == null){
            return resultado;
        }
        NodoDoble actual = recientePrimero ? cola : cabeza;

        while (actual != null){
            if(actual.movimiento.getSalidas() != null && salidaId.equals(actual.movimiento.getSalidas().getId())){
                resultado.add(actual.movimiento);
            }
            actual = recientePrimero ? actual.anterior : actual.siguiente;
        }
        return resultado;
    }

    public MovimientoHistorial obtenerUltimo(){
        return estaVacia() ? null : cola.movimiento;
    }

    public MovimientoHistorial obtenerPrimero(){
        return estaVacia() ? null : cabeza.movimiento;
    }

    public boolean estaVacia(){
        return cabeza == null;
    }

    public int tamanio(){
        return tamanio;
    }

    public void limpiar(){
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

}
