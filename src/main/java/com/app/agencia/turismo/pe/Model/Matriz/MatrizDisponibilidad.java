package com.app.agencia.turismo.pe.Model.Matriz;

import com.app.agencia.turismo.pe.Model.Salidas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MatrizDisponibilidad {

    private final List<Long> experienciaIds = new ArrayList<>();
    private final List<LocalDate> fechas = new ArrayList<>();

    private Integer[][] plazasDisponibles = new Integer[0][0];

    public void registrarOActualizarSalida(Salidas salidas) {
        if (salidas == null || salidas.getExperiencias() == null || salidas.getExperiencias().getId() == null
                || salidas.getFechaSalida() == null || salidas.getCupoMaximo() == null) {
            throw new IllegalStateException("Datos de salida incompletos para actualizar o registrar");
        }

        Long expId = salidas.getExperiencias().getId();
        LocalDate fecha = salidas.getFechaSalida().toLocalDate();
        int ocupado = salidas.getCupoOcupado() != null ? salidas.getCupoOcupado() : 0;
        int disponibles = Math.max(0, salidas.getCupoMaximo() - ocupado);

        int fila = obtenerOAgregarFila(expId);
        int col = obtenerOAgregarColumna(fecha);
        plazasDisponibles[fila][col] = disponibles;
    }

    public void eliminarCelda(Long experienciaId, LocalDate fecha) {
        int fila = experienciaIds.indexOf(experienciaId);
        int col = fechas.indexOf(fecha);
        if (fila >= 0 && col >= 0 && fila < plazasDisponibles.length && col < plazasDisponibles[fila].length) {
            plazasDisponibles[fila][col] = null;
        }
    }

    public Integer consultarDisponibilidad(Long experienciaId, LocalDate fecha) {
        int fila = experienciaIds.indexOf(experienciaId);
        int col = fechas.indexOf(fecha);
        if (fila < 0 || col < 0 || fila >= plazasDisponibles.length || col >= plazasDisponibles[fila].length) {
            return null;
        }
        return plazasDisponibles[fila][col];
    }

    public int totalDisponiblePorExperiencia(Long experienciaId) {
        int fila = experienciaIds.indexOf(experienciaId);
        if (fila < 0 || fila >= plazasDisponibles.length) {
            return 0;
        }
        int total = 0;
        for (int col = 0; col < plazasDisponibles[fila].length; col++) {
            if (plazasDisponibles[fila][col] != null) {
                total += plazasDisponibles[fila][col];
            }
        }
        return total;
    }

    public int totalDisponiblePorFecha(LocalDate fecha) {
        int col = fechas.indexOf(fecha);
        if (col < 0) {
            return 0;
        }
        int total = 0;
        for (int fila = 0; fila < plazasDisponibles.length; fila++) {
            if (col < plazasDisponibles[fila].length && plazasDisponibles[fila][col] != null) {
                total += plazasDisponibles[fila][col];
            }
        }
        return total;
    }

    public void limpiar() {
        experienciaIds.clear();
        fechas.clear();
        plazasDisponibles = new Integer[0][0];
    }

    private int obtenerOAgregarFila(Long experienciaId) {
        int idx = experienciaIds.indexOf(experienciaId);
        if (idx >= 0) {
            return idx;
        }
        experienciaIds.add(experienciaId);
        redimensionar(experienciaIds.size(), fechas.size());
        return experienciaIds.size() - 1;
    }

    private int obtenerOAgregarColumna(LocalDate fecha) {
        int idx = fechas.indexOf(fecha);
        if (idx >= 0) {
            return idx;
        }
        fechas.add(fecha);
        redimensionar(experienciaIds.size(), fechas.size());
        return fechas.size() - 1;
    }

    private void redimensionar(int nuevasFilas, int nuevasCols) {
        Integer[][] nuevaMatriz = new Integer[nuevasFilas][nuevasCols];
        int filasCopiar = Math.min(plazasDisponibles.length, nuevasFilas);
        for (int i = 0; i < filasCopiar; i++) {
            int colsOrigen = plazasDisponibles[i] != null ? plazasDisponibles[i].length : 0;
            int colsCopiar = Math.min(colsOrigen, nuevasCols);
            if (colsCopiar > 0) {
                System.arraycopy(plazasDisponibles[i], 0, nuevaMatriz[i], 0, colsCopiar);
            }
        }
        plazasDisponibles = nuevaMatriz;
    }

    public List<Long> getExperienciaIds() {
        return List.copyOf(experienciaIds);
    }

    public List<LocalDate> getFechas() {
        return List.copyOf(fechas);
    }

    public Integer[][] getPlazasDisponibles() {
        return plazasDisponibles;
    }
}