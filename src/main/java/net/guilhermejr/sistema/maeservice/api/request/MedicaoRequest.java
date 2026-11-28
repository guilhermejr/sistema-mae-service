package net.guilhermejr.sistema.maeservice.api.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/** Um turno. Campo vazio = não medido. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class MedicaoRequest {

    /** "13/8" ou "130/80". O serviço aceita só esse formato; o frontend troca vírgula por barra. */
    @Pattern(regexp = "\\d{1,3}/\\d{1,3}", message = "deve ser como 13/8")
    private String pa;

    @Min(20)
    @Max(250)
    private Integer fc;

    @DecimalMin("30.0")
    @DecimalMax("45.0")
    @Digits(integer = 2, fraction = 2)
    private BigDecimal temperatura;

    @Min(50)
    @Max(100)
    private Integer oxigenacao;

}
