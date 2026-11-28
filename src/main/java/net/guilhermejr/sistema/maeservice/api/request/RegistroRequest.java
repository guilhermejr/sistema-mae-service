package net.guilhermejr.sistema.maeservice.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

/**
 * O dia inteiro, lançado de uma vez à noite. A data só vale no POST: no PUT o dia
 * vem no caminho e não muda.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RegistroRequest {

    private LocalDate data;

    @Valid
    private MedicaoRequest manha;

    @Valid
    private MedicaoRequest tarde;

    @Valid
    private MedicaoRequest noite;

    @Min(0)
    @Max(99)
    private Integer diurese;

    private Boolean dejecoes;

    @Size(max = 5000)
    private String observacoes;

}
