package net.guilhermejr.sistema.maeservice.api.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class RegistroResponse {

    private LocalDate data;
    /** Turnos sempre presentes; um turno não medido vem com os campos null. */
    private Turno manha;
    private Turno tarde;
    private Turno noite;
    private Integer diurese;
    private Boolean dejecoes;
    private String observacoes;
    private LocalDateTime criado;
    private LocalDateTime atualizado;

    public record Turno(String pa, Integer fc, BigDecimal temperatura, Integer oxigenacao) {
    }

}
