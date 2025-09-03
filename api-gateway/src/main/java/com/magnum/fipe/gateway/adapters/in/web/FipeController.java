package com.magnum.fipe.gateway.adapters.in.web;

import com.magnum.fipe.common.dto.AtualizaModeloRequest;
import com.magnum.fipe.common.events.MarcaEvent;
import com.magnum.fipe.gateway.adapters.out.kafka.MarcaProducer;
import com.magnum.fipe.gateway.adapters.out.persistence.VeiculoModeloEntity;
import com.magnum.fipe.gateway.adapters.out.persistence.VeiculoModeloRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/fipe")
public class FipeController {
    private final MarcaProducer producer;
    private final VeiculoModeloRepository repo;

    public FipeController(MarcaProducer producer, VeiculoModeloRepository repo){
        this.producer = producer; this.repo = repo;
    }

    @PostMapping("/carga-inicial")
    public ResponseEntity<Void> carga(@RequestParam("tipo") String tipo) {
        producer.publicar(new MarcaEvent(tipo,"59","CHEVROLET"));
        producer.publicar(new MarcaEvent(tipo,"21","FIAT"));
        return ResponseEntity.accepted().build();
    }

    @Cacheable(value="marcas", key="#p0")
    @GetMapping("/marcas")
    public List<String> marcas(@RequestParam("tipo") String tipo) {
        return repo.findByTipo(tipo).stream().map(VeiculoModeloEntity::getNomeMarca).distinct().toList();
    }

    @Cacheable(value="modelos", key="#p1 + ':' + #p0")
    @GetMapping("/modelos")
    public List<String> modelos(@RequestParam("marca") String marca, @RequestParam("tipo") String tipo) {
        return repo.findByNomeMarcaAndTipo(marca, tipo).stream().map(VeiculoModeloEntity::getNomeModelo).toList();
    }

    @PutMapping("/modelos/{codigoModelo}")
    public ResponseEntity<Void> atualizar(@PathVariable("codigoModelo") String codigoModelo,
                                          @RequestBody AtualizaModeloRequest req) {
        var e = repo.findByCodigoModelo(codigoModelo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        e.setNomeModelo(req.novoModelo());
        e.setObservacoes(req.observacoes());
        repo.save(e);
        return ResponseEntity.noContent().build();
    }
}
