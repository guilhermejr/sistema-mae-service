package net.guilhermejr.sistema.maeservice.domain.repository;

import net.guilhermejr.sistema.maeservice.domain.entity.Registro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, LocalDate> {

    List<Registro> findAllByDataBetweenOrderByDataAsc(LocalDate inicio, LocalDate fim);

}
