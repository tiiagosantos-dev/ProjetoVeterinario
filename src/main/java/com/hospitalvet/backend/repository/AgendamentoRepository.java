package com.hospitalvet.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;


import com.hospitalvet.backend.model.Agendamento;


public interface AgendamentoRepository extends JpaRepository<Agendamento, Integer> {
    List<Agendamento> findByUsuarioId(Integer idUsuario); // ou int, se for o tipo correto
}
