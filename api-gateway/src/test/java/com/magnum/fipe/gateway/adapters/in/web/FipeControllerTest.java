package com.magnum.fipe.gateway.adapters.in.web;
import com.magnum.fipe.common.events.MarcaEvent;
import com.magnum.fipe.gateway.adapters.out.kafka.MarcaProducer;
import com.magnum.fipe.gateway.adapters.out.persistence.VeiculoModeloEntity;
import com.magnum.fipe.gateway.adapters.out.persistence.VeiculoModeloRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FipeController.class)
@AutoConfigureMockMvc(addFilters = false)
class FipeControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private MarcaProducer producer;

    @MockBean
    private VeiculoModeloRepository repo;

    @Test
    void cargaInicial_retorna202_e_publicaDuasMarcas() throws Exception {
        mvc.perform(post("/fipe/carga-inicial").param("tipo", "carros"))
                .andExpect(status().isAccepted());

        ArgumentCaptor<MarcaEvent> captor = ArgumentCaptor.forClass(MarcaEvent.class);
        verify(producer, times(2)).publicar(captor.capture());

        var events = captor.getAllValues();
        assertThat(events).hasSize(2);
        assertThat(events).extracting(MarcaEvent::tipo)
                .containsOnly("carros");
        assertThat(events).extracting(MarcaEvent::codigoMarca)
                .containsExactlyInAnyOrder("59", "21");
        assertThat(events).extracting(MarcaEvent::nomeMarca)
                .containsExactlyInAnyOrder("CHEVROLET", "FIAT");
    }

    @Test
    void marcas_ok_retornaListaDistinctPorTipo() throws Exception {
        var a = new VeiculoModeloEntity(); a.setNomeMarca("CHEVROLET"); a.setTipo("carros");
        var b = new VeiculoModeloEntity(); b.setNomeMarca("FIAT");       b.setTipo("carros");
        var dup = new VeiculoModeloEntity(); dup.setNomeMarca("FIAT");   dup.setTipo("carros");
        given(repo.findByTipo("carros")).willReturn(List.of(a, b, dup));

        mvc.perform(get("/fipe/marcas").param("tipo", "carros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*]", containsInAnyOrder("CHEVROLET", "FIAT")));
    }

    @Test
    void modelos_ok_retornaListaPorMarcaETipo() throws Exception {
        var m1 = new VeiculoModeloEntity(); m1.setNomeMarca("CHEVROLET"); m1.setTipo("carros"); m1.setNomeModelo("ONIX");
        var m2 = new VeiculoModeloEntity(); m2.setNomeMarca("CHEVROLET"); m2.setTipo("carros"); m2.setNomeModelo("PRISMA");
        given(repo.findByNomeMarcaAndTipo("CHEVROLET", "carros")).willReturn(List.of(m1, m2));

        mvc.perform(get("/fipe/modelos")
                        .param("marca", "CHEVROLET")
                        .param("tipo", "carros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*]", containsInAnyOrder("ONIX", "PRISMA")));
    }

    @Test
    void atualizar_ok_noContent_e_salvaComNovosCampos() throws Exception {
        var existente = new VeiculoModeloEntity();
        existente.setCodigoModelo("59-001");
        existente.setNomeModelo("ANTIGO");
        given(repo.findByCodigoModelo("59-001")).willReturn(Optional.of(existente));

        var body = """
                {
                  "novoModelo": "ONIX 1.0",
                  "observacoes": "ajuste de nome"
                }
                """;

        mvc.perform(put("/fipe/modelos/59-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        ArgumentCaptor<VeiculoModeloEntity> captor = ArgumentCaptor.forClass(VeiculoModeloEntity.class);
        verify(repo).save(captor.capture());
        var salvo = captor.getValue();
        assertThat(salvo.getNomeModelo()).isEqualTo("ONIX 1.0");
        assertThat(salvo.getObservacoes()).isEqualTo("ajuste de nome");
    }
}
