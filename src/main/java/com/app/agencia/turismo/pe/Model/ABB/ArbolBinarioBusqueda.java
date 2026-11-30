package com.app.agencia.turismo.pe.Model.ABB;
import com.app.agencia.turismo.pe.Model.Salidas;
import java.util.ArrayList;
import java.util.List;

public class ArbolBinarioBusqueda {

    private NodoABB raiz;

    public ArbolBinarioBusqueda(){
        this.raiz = null;
    }

    public void insertar(Salidas salidas){
        if(salidas == null || salidas.getId() == null){
            throw  new IllegalStateException("La salida y su ID no pueden ser nulos");
        }
        raiz = insertarRec(raiz, salidas);
    }

    private NodoABB insertarRec (NodoABB actual, Salidas salidas){
        if(actual == null){
            return new NodoABB(salidas);
        }
        if(salidas.getId() < actual.getClave()){
            actual.setIzquierdo(insertarRec(actual.getIzquierdo(), salidas));
        } else if(salidas.getId() > actual.getClave()){
            actual.setDerecho(insertarRec(actual.getDerecho(), salidas));
        } else {
            actual.setSalidas(salidas);
        }
        return actual;
    }

    public Salidas buscar(Long idSalidas){
        NodoABB actual = raiz;
        while(actual != null){
            if(idSalidas.equals(actual.getClave())){
                return actual.getSalidas();
            } else if(idSalidas < actual.getClave()){
                actual = actual.getIzquierdo();
            } else {
                actual = actual.getDerecho();
            }
        }
        return null;
    }

    private NodoABB eliminarRec(NodoABB actual, Long idSalidas){
        if(actual == null){
            return null;
        }
        if(idSalidas < actual.getClave()){
            actual.setIzquierdo(eliminarRec(actual.getIzquierdo(), idSalidas));
        } else if (idSalidas > actual.getClave()){
            actual.setDerecho(eliminarRec(actual.getDerecho(), idSalidas));
        } else {
            if(actual.getIzquierdo()==null && actual.getDerecho()==null){
                return null;
            }

            if(actual.getIzquierdo()== null){
                return actual.getDerecho();
            }

            if(actual.getDerecho() == null){
                return actual.getIzquierdo();
            }

            NodoABB sucesor = encontrarMinimo(actual.getDerecho());
            actual.setSalidas(sucesor.getSalidas());
            actual.setDerecho(eliminarRec(actual.getDerecho(), sucesor.getClave()));
        }
        return actual;
    }

    private NodoABB encontrarMinimo(NodoABB nodo){
        while (nodo.getIzquierdo() != null){
            nodo = nodo.getIzquierdo();
        }
        return nodo;
    }

    private void inOrdenRec(NodoABB actual, List<Salidas> resultado){
        if(actual != null){
            inOrdenRec(actual.getIzquierdo(), resultado);
            resultado.add(actual.getSalidas());
            inOrdenRec(actual.getDerecho(), resultado);
        }
    }

    public List<Salidas> listarInOrden() {
        List<Salidas> resultado = new ArrayList<>();
        inOrdenRec(this.raiz, resultado);
        return resultado;
    }

    public void eliminar(Long idSalidas) {
        if (idSalidas == null) {
            return;
        }
        this.raiz = eliminarRec(this.raiz, idSalidas);
    }

    public void limpiar(){
        this.raiz = null;
    }
}
