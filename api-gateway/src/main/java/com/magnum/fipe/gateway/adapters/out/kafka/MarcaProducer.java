package com.magnum.fipe.gateway.adapters.out.kafka;
import com.magnum.fipe.common.events.MarcaEvent; import org.springframework.beans.factory.annotation.Value; import org.springframework.kafka.core.KafkaTemplate; import org.springframework.stereotype.Service; import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor
public class MarcaProducer {
  private final KafkaTemplate<String, MarcaEvent> kafka;
  @Value("${app.kafka.topics.marcas:fipe.marcas}") private String topic;
  public void publicar(MarcaEvent event){ kafka.send(topic, event.codigoMarca(), event); }
}
