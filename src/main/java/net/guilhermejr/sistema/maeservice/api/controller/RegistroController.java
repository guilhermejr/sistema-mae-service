package net.guilhermejr.sistema.maeservice.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.guilhermejr.sistema.maeservice.api.request.RegistroRequest;
import net.guilhermejr.sistema.maeservice.api.response.RegistroResponse;
import net.guilhermejr.sistema.maeservice.service.RegistroService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Log4j2
@RequiredArgsConstructor
@RestController
@PreAuthorize("hasAnyRole('MAE')")
@RequestMapping("/registros")
public class RegistroController {

    private final RegistroService registroService;

    @GetMapping
    public ResponseEntity<List<RegistroResponse>> listar(@RequestParam int ano, @RequestParam int mes) {

        log.info("Listando registros de {}/{}", mes, ano);
        return ResponseEntity.status(HttpStatus.OK).body(registroService.listar(ano, mes));

    }

    @GetMapping("/{data}")
    public ResponseEntity<RegistroResponse> detalhar(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {

        log.info("Detalhando o dia {}", data);
        return ResponseEntity.status(HttpStatus.OK).body(registroService.detalhar(data));

    }

    @PostMapping
    public ResponseEntity<RegistroResponse> inserir(@Valid @RequestBody RegistroRequest request) {

        log.info("Inserindo registro: {}", request.getData());
        return ResponseEntity.status(HttpStatus.CREATED).body(registroService.inserir(request));

    }

    @PutMapping("/{data}")
    public ResponseEntity<RegistroResponse> atualizar(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                                      @Valid @RequestBody RegistroRequest request) {

        log.info("Atualizando o dia {}", data);
        return ResponseEntity.status(HttpStatus.OK).body(registroService.atualizar(data, request));

    }

    @DeleteMapping("/{data}")
    public ResponseEntity<Void> apagar(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {

        log.info("Apagando o dia {}", data);
        registroService.apagar(data);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

    }

}
