package com.app.agencia.turismo.pe.Repository;
import com.app.agencia.turismo.pe.Model.Salidas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalidasRepository extends JpaRepository<Salidas, Long> {
    List<Salidas> findByExperiencias_Id(Long experienciaId);
}
