package com.magnum.fipe.common.dto;
import jakarta.validation.constraints.NotBlank;
public record AtualizaModeloRequest(@NotBlank String novoModelo, String observacoes) {}
