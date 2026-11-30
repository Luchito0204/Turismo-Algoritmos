package com.app.agencia.turismo.pe.Service;
import com.app.agencia.turismo.pe.Model.MovimientoHistorial;
import com.app.agencia.turismo.pe.Model.SolicitudEspera;
import java.time.LocalDateTime;
import java.util.List;

public record EstadoSalidaDTO (Long salidaId, String experienciaNombre, LocalDateTime fechaSalida, int cupoMaximo, int cupoOcupado, int cupoDisponible, List<SolicitudEspera> listaEspera, List<MovimientoHistorial> historialMovimientos){
}
