package net.guilhermejr.sistema.maeservice.service;

import net.guilhermejr.sistema.maeservice.api.request.MedicaoRequest;
import net.guilhermejr.sistema.maeservice.api.request.RegistroRequest;
import net.guilhermejr.sistema.maeservice.api.response.RegistroResponse;
import net.guilhermejr.sistema.maeservice.domain.entity.Registro;
import net.guilhermejr.sistema.maeservice.domain.repository.RegistroRepository;
import net.guilhermejr.sistema.maeservice.exception.ExceptionDefault;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegistroServiceTest {

    // 28/11/2026 às 22h na Bahia já é 29/11 em UTC: o "hoje" tem de continuar sendo 28.
    private static final Clock NOITE_NA_BAHIA = Clock.fixed(Instant.parse("2026-11-29T01:00:00Z"), ZoneId.of("America/Bahia"));

    private final RegistroRepository repository = mock(RegistroRepository.class);
    private final RegistroService service = new RegistroService(repository, NOITE_NA_BAHIA);

    private static RegistroRequest dia(LocalDate data) {
        RegistroRequest request = new RegistroRequest();
        request.setData(data);
        request.setManha(new MedicaoRequest("13/8", 88, new BigDecimal("36.2"), 97));
        return request;
    }

    @Test
    void lancaODiaDeHojeANoite() {

        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        RegistroResponse resposta = service.inserir(dia(LocalDate.of(2026, 11, 28)));
        assertEquals("13/8", resposta.getManha().pa());

    }

    @Test
    void recusaDataNoFuturo() {

        ExceptionDefault erro = assertThrows(ExceptionDefault.class, () -> service.inserir(dia(LocalDate.of(2026, 11, 29))));
        assertEquals("A data não pode ser no futuro.", erro.getMessage());

    }

    @Test
    void recusaDiaJaLancado() {

        when(repository.existsById(LocalDate.of(2026, 11, 27))).thenReturn(true);
        ExceptionDefault erro = assertThrows(ExceptionDefault.class, () -> service.inserir(dia(LocalDate.of(2026, 11, 27))));
        assertTrue(erro.getMessage().startsWith("O dia 27/11/2026 já foi lançado"));
        verify(repository, never()).save(any());

    }

    @Test
    void turnoSemNenhumValorViraNull() {

        assertNull(RegistroService.medicao(new MedicaoRequest("  ", null, null, null)));
        assertNull(RegistroService.medicao(null));
        assertNotNull(RegistroService.medicao(new MedicaoRequest(null, null, null, 95)));

    }

    @Test
    void recusaDiaTodoVazio() {

        RegistroRequest request = new RegistroRequest();
        request.setManha(new MedicaoRequest("", null, null, null));
        request.setObservacoes("   ");
        assertThrows(ExceptionDefault.class, () -> RegistroService.preencher(new Registro(), request));

    }

    @Test
    void turnoNaoMedidoVemComCamposNull() {

        Registro registro = new Registro();
        registro.setData(LocalDate.of(2026, 10, 8));
        registro.setDiurese(3);
        RegistroResponse resposta = RegistroService.resposta(registro);
        assertNotNull(resposta.getManha());
        assertNull(resposta.getManha().pa());

    }

    @Test
    void mesInvalido() {
        assertThrows(ExceptionDefault.class, () -> service.listar(2026, 13));
    }

}
