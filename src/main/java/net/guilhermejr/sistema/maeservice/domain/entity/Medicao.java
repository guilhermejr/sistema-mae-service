package net.guilhermejr.sistema.maeservice.domain.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/** O que é medido em cada turno. Tudo opcional: há dias com só um turno medido. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Medicao implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Pressão arterial como foi digitada, "13/8". */
    private String pa;

    /** Frequência cardíaca, bpm. */
    private Integer fc;

    /** °C. */
    private BigDecimal temperatura;

    /** Saturação de oxigênio, %. */
    private Integer oxigenacao;

}
