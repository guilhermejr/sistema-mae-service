package net.guilhermejr.sistema.maeservice.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** Um dia de medições. O dia é a chave: não há dois registros na mesma data. */
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@Entity
@Table(name = "registros")
public class Registro implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @EqualsAndHashCode.Include
    private LocalDate data;

    @Embedded
    @AttributeOverride(name = "pa", column = @Column(name = "pa_manha"))
    @AttributeOverride(name = "fc", column = @Column(name = "fc_manha"))
    @AttributeOverride(name = "temperatura", column = @Column(name = "temperatura_manha"))
    @AttributeOverride(name = "oxigenacao", column = @Column(name = "oxigenacao_manha"))
    private Medicao manha;

    @Embedded
    @AttributeOverride(name = "pa", column = @Column(name = "pa_tarde"))
    @AttributeOverride(name = "fc", column = @Column(name = "fc_tarde"))
    @AttributeOverride(name = "temperatura", column = @Column(name = "temperatura_tarde"))
    @AttributeOverride(name = "oxigenacao", column = @Column(name = "oxigenacao_tarde"))
    private Medicao tarde;

    @Embedded
    @AttributeOverride(name = "pa", column = @Column(name = "pa_noite"))
    @AttributeOverride(name = "fc", column = @Column(name = "fc_noite"))
    @AttributeOverride(name = "temperatura", column = @Column(name = "temperatura_noite"))
    @AttributeOverride(name = "oxigenacao", column = @Column(name = "oxigenacao_noite"))
    private Medicao noite;

    private Integer diurese;

    private Boolean dejecoes;

    private String observacoes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criado;

    @Column(nullable = false)
    private LocalDateTime atualizado;

    @PrePersist
    void aoInserir() {
        criado = LocalDateTime.now(ZoneOffset.UTC);
        atualizado = criado;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizado = LocalDateTime.now(ZoneOffset.UTC);
    }

}
