package net.guilhermejr.sistema.maeservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class RelogioConfig {

    /** O dia do lançamento é o da Bahia, mesmo rodando fora do container (local, sem TZ). */
    @Bean
    Clock relogio() {
        return Clock.system(ZoneId.of("America/Bahia"));
    }

}
