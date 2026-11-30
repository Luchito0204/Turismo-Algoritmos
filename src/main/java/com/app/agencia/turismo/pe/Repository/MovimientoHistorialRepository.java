package com.app.agencia.turismo.pe.Repository;
import com.app.agencia.turismo.pe.Model.MovimientoHistorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface MovimientoHistorialRepository extends JpaRepository<MovimientoHistorial, Long>{

    List<MovimientoHistorial> findAllByOrderBySecuenciaAsc();

    List<MovimientoHistorial> findBySalidasIdOrderBySecuenciaAsc(Long salidasId);

    @Query("SELECT COALESCE(MAX(m.secuencia), 0) FROM MovimientoHistorial m")
    Long obtenerUltimaSecuencia();
}
