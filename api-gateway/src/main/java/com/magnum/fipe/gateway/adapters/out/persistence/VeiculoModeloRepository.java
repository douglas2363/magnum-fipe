package com.magnum.fipe.gateway.adapters.out.persistence;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface VeiculoModeloRepository extends JpaRepository<VeiculoModeloEntity, Long> {
  List<VeiculoModeloEntity> findByTipo(String tipo);
  List<VeiculoModeloEntity> findByNomeMarcaAndTipo(String nomeMarca, String tipo);
  Optional<VeiculoModeloEntity> findByCodigoModelo(String codigoModelo);
}
