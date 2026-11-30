package com.app.agencia.turismo.pe.Model.Colas;
import com.app.agencia.turismo.pe.Model.SolicitudEspera;
import java.util.ArrayList;
import java.util.List;

public class ColaEspera {

    private static class NodoCola{
        private final SolicitudEspera solicitud;
        private NodoCola siguiente;

        private NodoCola(SolicitudEspera solicitud){
            this.solicitud = solicitud;
            this.siguiente = null;
        }
    }

    private NodoCola frente;
    private NodoCola fin;
    private int tamanio;

    public ColaEspera(){
        this.frente = null;
        this.fin = null;
        this.tamanio = 0;
    }

    public void encolar(SolicitudEspera solicitud){
        if(solicitud == null){
            throw new IllegalStateException("La solicitud de espera no puede ser nulo");
        }

        NodoCola nuevo = new NodoCola(solicitud);
        if(estaVacia()){
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        tamanio++;
    }

    public SolicitudEspera desencolar(){
        if(estaVacia()){
            return null;
        }
        SolicitudEspera atendida = frente.solicitud;
        frente = frente.siguiente;
        if(frente == null){
            fin = null;
        }
        tamanio--;
        return atendida;
    }

    public SolicitudEspera verFrente(){
        return estaVacia() ? null : frente.solicitud;
    }

    public boolean contieneUsuario(Long usuarioId){
        if(usuarioId == null){
            return false;
        }
        NodoCola actual = frente;
        while (actual != null){
            if(actual.solicitud.getUsuario() != null && usuarioId.equals(actual.solicitud.getUsuario().getId())){
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public List<SolicitudEspera> listarSolicitudes(){
        List<SolicitudEspera> lista = new ArrayList<>(tamanio);
        NodoCola actual = frente;
        while (actual != null){
            lista.add(actual.solicitud);
            actual = actual.siguiente;
        }
        return lista;
    }

    public boolean estaVacia(){
        return frente== null;
    }
    public int tamanio(){
        return tamanio;
    }

    public void limpiar(){
        this.frente = null;
        this.fin = null;
        this.tamanio= 0;
    }
}
