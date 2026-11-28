package net.guilhermejr.sistema.maeservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.guilhermejr.sistema.maeservice.api.request.MedicaoRequest;
import net.guilhermejr.sistema.maeservice.api.request.RegistroRequest;
import net.guilhermejr.sistema.maeservice.api.response.RegistroResponse;
import net.guilhermejr.sistema.maeservice.domain.entity.Medicao;
import net.guilhermejr.sistema.maeservice.domain.entity.Registro;
import net.guilhermejr.sistema.maeservice.domain.repository.RegistroRepository;
import net.guilhermejr.sistema.maeservice.exception.ExceptionDefault;
import net.guilhermejr.sistema.maeservice.exception.ExceptionNotFound;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

@Log4j2
@RequiredArgsConstructor
@Service
public class RegistroService {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RegistroRepository registroRepository;
    /** Fuso da Bahia, o do container (TZ no Dockerfile): à noite o "hoje" ainda é o dia que está sendo lançado. */
    private final Clock relogio;

    @Transactional(readOnly = true)
    public List<RegistroResponse> listar(int ano, int mes) {

        YearMonth mesAno;
        try {
            mesAno = YearMonth.of(ano, mes);
        } catch (DateTimeException e) {
            throw new ExceptionDefault("Mês inválido.");
        }
        return registroRepository.findAllByDataBetweenOrderByDataAsc(mesAno.atDay(1), mesAno.atEndOfMonth()).stream()
                .map(RegistroService::resposta)
                .toList();

    }

    @Transactional(readOnly = true)
    public RegistroResponse detalhar(LocalDate data) {
        return resposta(registro(data));
    }

    @Transactional
    public RegistroResponse inserir(RegistroRequest request) {

        LocalDate data = request.getData();
        if (data == null) {
            throw new ExceptionDefault("Informe a data.");
        }
        if (data.isAfter(LocalDate.now(relogio))) {
            throw new ExceptionDefault("A data não pode ser no futuro.");
        }
        if (registroRepository.existsById(data)) {
            throw new ExceptionDefault("O dia " + data.format(DATA_BR) + " já foi lançado. Abra-o na lista para editar.");
        }
        Registro registro = new Registro();
        registro.setData(data);
        preencher(registro, request);
        log.info("Lançando o dia {}", data);
        return resposta(registroRepository.save(registro));

    }

    @Transactional
    public RegistroResponse atualizar(LocalDate data, RegistroRequest request) {

        Registro registro = registro(data);
        preencher(registro, request);
        return resposta(registroRepository.saveAndFlush(registro));

    }

    @Transactional
    public void apagar(LocalDate data) {
        registroRepository.delete(registro(data));
    }

    private Registro registro(LocalDate data) {
        return registroRepository.findById(data)
                .orElseThrow(() -> new ExceptionNotFound("Nenhum registro em " + data.format(DATA_BR) + "."));
    }

    static void preencher(Registro registro, RegistroRequest request) {

        Medicao manha = medicao(request.getManha());
        Medicao tarde = medicao(request.getTarde());
        Medicao noite = medicao(request.getNoite());
        String observacoes = semVazio(request.getObservacoes());
        boolean algumValor = Stream.of(manha, tarde, noite).anyMatch(m -> m != null)
                || request.getDiurese() != null || request.getDejecoes() != null || observacoes != null;
        if (!algumValor) {
            throw new ExceptionDefault("Preencha pelo menos uma medição.");
        }
        registro.setManha(manha);
        registro.setTarde(tarde);
        registro.setNoite(noite);
        registro.setDiurese(request.getDiurese());
        registro.setDejecoes(request.getDejecoes());
        registro.setObservacoes(observacoes);

    }

    /** null quando o turno não tem nenhum valor, como o Hibernate lê um embutido todo vazio. */
    static Medicao medicao(MedicaoRequest request) {

        if (request == null) {
            return null;
        }
        String pa = semVazio(request.getPa());
        if (pa == null && request.getFc() == null && request.getTemperatura() == null && request.getOxigenacao() == null) {
            return null;
        }
        return new Medicao(pa, request.getFc(), request.getTemperatura(), request.getOxigenacao());

    }

    private static String semVazio(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

    static RegistroResponse resposta(Registro registro) {

        return RegistroResponse.builder()
                .data(registro.getData())
                .manha(turno(registro.getManha()))
                .tarde(turno(registro.getTarde()))
                .noite(turno(registro.getNoite()))
                .diurese(registro.getDiurese())
                .dejecoes(registro.getDejecoes())
                .observacoes(registro.getObservacoes())
                .criado(registro.getCriado())
                .atualizado(registro.getAtualizado())
                .build();

    }

    private static RegistroResponse.Turno turno(Medicao medicao) {

        if (medicao == null) {
            return new RegistroResponse.Turno(null, null, null, null);
        }
        return new RegistroResponse.Turno(medicao.getPa(), medicao.getFc(), medicao.getTemperatura(), medicao.getOxigenacao());

    }

}
