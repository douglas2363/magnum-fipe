package com.magnum.fipe.worker.adapters.in.kafka;
import com.magnum.fipe.common.events.MarcaEvent;
import com.magnum.fipe.worker.adapters.out.persistence.VeiculoModeloEntity;
import com.magnum.fipe.worker.adapters.out.persistence.VeiculoModeloRepository;
import org.junit.jupiter.api.Test; import org.mockito.ArgumentCaptor; import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertEquals; import static org.mockito.Mockito.verify;
class MarcaConsumerTest {
  @Test void onMessage_salva(){
    var repo = Mockito.mock(VeiculoModeloRepository.class);
    var c = new MarcaConsumer(repo);
    c.onMessage(new MarcaEvent("carros","59","CHEVROLET"));
    var captor = ArgumentCaptor.forClass(VeiculoModeloEntity.class); verify(repo).save(captor.capture());
    var e = captor.getValue(); assertEquals("carros", e.getTipo()); assertEquals("59", e.getCodigoMarca()); assertEquals("CHEVROLET", e.getNomeMarca()); assertEquals("59-001", e.getCodigoModelo());
  }
}
