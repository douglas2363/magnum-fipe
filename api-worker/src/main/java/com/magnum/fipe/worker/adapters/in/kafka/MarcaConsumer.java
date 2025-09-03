package com.magnum.fipe.worker.adapters.in.kafka;
import com.magnum.fipe.common.events.MarcaEvent;
import com.magnum.fipe.worker.adapters.out.persistence.VeiculoModeloEntity;
import com.magnum.fipe.worker.adapters.out.persistence.VeiculoModeloRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener; import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MarcaConsumer {
  private static final Logger log = LoggerFactory.getLogger(MarcaConsumer.class);
  private final VeiculoModeloRepository repo;

  @KafkaListener(topics = "${app.kafka.topics.marcas:fipe.marcas}", groupId = "worker")
  public void onMessage(MarcaEvent event){
    log.info("Recebi marca: {} - {}", event.codigoMarca(), event.nomeMarca());
    VeiculoModeloEntity e = new VeiculoModeloEntity();
    e.setTipo(event.tipo());
    e.setCodigoMarca(event.codigoMarca());
    e.setNomeMarca(event.nomeMarca());
    e.setCodigoModelo(event.codigoMarca()+"-001");
    e.setNomeModelo("MODELO-"+event.nomeMarca());
    repo.save(e);
  }
}
