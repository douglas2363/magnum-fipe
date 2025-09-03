package com.magnum.fipe.gateway.adapters.out.kafka;
import com.magnum.fipe.common.events.MarcaEvent; import org.junit.jupiter.api.Test; import org.mockito.Mockito;
import org.springframework.kafka.core.KafkaTemplate; import static org.mockito.ArgumentMatchers.anyString; import static org.mockito.Mockito.verify;
class MarcaProducerUnitTest {
  @Test void publicar_envia(){
    KafkaTemplate<String, MarcaEvent> tpl = Mockito.mock(KafkaTemplate.class);
    MarcaProducer p = new MarcaProducer(tpl);
    p.publicar(new MarcaEvent("carros","59","CHEVROLET"));
    verify(tpl).send(anyString(), anyString(), Mockito.any(MarcaEvent.class));
  }
}
