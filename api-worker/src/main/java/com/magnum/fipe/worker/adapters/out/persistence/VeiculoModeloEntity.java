package com.magnum.fipe.worker.adapters.out.persistence;
import jakarta.persistence.*; import lombok.*;
@Entity
@Table(name="veiculo_modelo")
@Getter
@Setter
@NoArgsConstructor
public class VeiculoModeloEntity {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  private String tipo;
  private String codigoMarca;
  private String nomeMarca;
  private String codigoModelo;
  private String nomeModelo;
  @Column(columnDefinition="text")
  private String observacoes;
}
