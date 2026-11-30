package com.app.agencia.turismo.pe.Model.Arreglos;
import com.app.agencia.turismo.pe.Model.Salidas;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class CatalogoSalidas {

    private static final int CAPACIDAD_INICIAL = 16;

    private Salidas[] elementos;
    private int tamanio;

    public CatalogoSalidas(){
        this.elementos = new Salidas[CAPACIDAD_INICIAL];
        this.tamanio = 0;
    }

    public void agregarOActualizar(Salidas salidas){
        if(salidas == null || salidas.getId() == null){
            throw new IllegalStateException("La salida y su ID son obligatorios");
        }
        if(salidas.getExperiencias() == null || salidas.getFechaSalida() == null){
            throw new IllegalStateException("La experiencia y la fecha de salida son obligatorias");
        }
        if(salidas.getCupoMaximo() == null || salidas.getCupoMaximo() <=0){
            throw new IllegalStateException("El cupo maximo debe de ser positivo");
        }
        int indiceExistente = indiceDeId(salidas.getId());
        if(indiceExistente >= 0){
            elementos[indiceExistente] = salidas;
            return;
        }
        if(tamanio == elementos.length){
            redimensionar(elementos.length*2);
        }
        elementos[tamanio++] = salidas;
    }

    public Salidas obtenerPorIndice(int indice){
        if(indice<0 || indice>= tamanio){
            throw new IndexOutOfBoundsException("Indice fuera del rango en el arreglo");
        }
        return elementos[indice];
    }

    public Salidas buscarPorId(Long idSalidas){
        int idx = indiceDeId(idSalidas);
        return idx >=0 ? elementos[idx] : null;
    }

    public boolean eliminarPorId(Long idSalidas){
        int idx = indiceDeId(idSalidas);
        if(idx < 0 ){
            return false;
        }
        for(int i = idx; i< tamanio -1 ; i++){
            elementos[i] = elementos[i+1];
        }
        elementos[--tamanio] = null;
        return true;
    }

    public List<Salidas> filtrarPorFecha(LocalDate fecha){
        List<Salidas> resultado = new ArrayList<>();
        for(int i=0; i< tamanio; i++){
            Salidas s = elementos[i];
            if(s.getFechaSalida() != null && fecha.equals(s.getFechaSalida().toLocalDate())){
                resultado.add(s);
            }
        }
        return resultado;
    }
    public int tamanio(){
        return tamanio;
    }

    public void limpiar(){
        this.elementos = new Salidas[CAPACIDAD_INICIAL];
        this.tamanio = 0;
    }

    private int indiceDeId(Long idSalidas){
        if(idSalidas == null){
            return -1;
        }
        for(int i = 0; i < tamanio; i ++){
            if (elementos[i]!= null && idSalidas.equals(elementos[i].getId())) {
                return i;
            }
        }
        return -1;
    }

    private void redimensionar(int nuevaCpacidad){
        Salidas[] nuevoArreglo = new Salidas[nuevaCpacidad];
        System.arraycopy(elementos, 0, nuevoArreglo, 0, tamanio);
        elementos = nuevoArreglo;
    }

    public List<Salidas> listarTodas() {
        List<Salidas> resultado = new ArrayList<>();
        for (int i = 0; i < tamanio; i++) {
            if (elementos[i] != null) {
                resultado.add(elementos[i]);
            }
        }
        return resultado;
    }
}
