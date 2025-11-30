package com.hospitalvet.backend.controller;

import com.hospitalvet.backend.model.Agendamento;
import com.hospitalvet.backend.model.Animal;
import com.hospitalvet.backend.model.Usuario;
import com.hospitalvet.backend.repository.AgendamentoRepository;
import com.hospitalvet.backend.repository.AnimalRepository;
import com.hospitalvet.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AnimalRepository animalRepository;

    private Usuario getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return usuarioRepository.findByEmail(email).orElse(null);
    }

    @GetMapping
    public ResponseEntity<List<Agendamento>> listarAgendamentosDoUsuario() {
        Usuario usuario = getAuthenticatedUser();
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(agendamentoRepository.findByUsuario(usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Agendamento> obterAgendamentoPorId(@PathVariable Integer id) {
        Usuario usuario = getAuthenticatedUser();
        Optional<Agendamento> agendamentoOpt = agendamentoRepository.findById(id);

        if (agendamentoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Agendamento agendamento = agendamentoOpt.get();
        if (usuario == null || !agendamento.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(agendamento);
    }

    @PostMapping
    public ResponseEntity<?> criarAgendamento(@RequestBody Agendamento agendamento) {
        Usuario usuario = getAuthenticatedUser();
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Verifica se o animal pertence ao usuário autenticado
        Optional<Animal> animalOpt = animalRepository.findById(agendamento.getAnimal().getId());
        if (animalOpt.isEmpty() || !animalOpt.get().getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Este animal não pertence ao usuário.");
        }

        agendamento.setUsuario(usuario);
        Agendamento agendamentoSalvo = agendamentoRepository.save(agendamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(agendamentoSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarAgendamento(@PathVariable Integer id, @RequestBody Agendamento agendamentoDetalhes) {
        Usuario usuario = getAuthenticatedUser();
        Optional<Agendamento> agendamentoOpt = agendamentoRepository.findById(id);

        if (agendamentoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Agendamento agendamentoExistente = agendamentoOpt.get();
        if (usuario == null || !agendamentoExistente.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Verifica se o novo animal (se for alterado) também pertence ao usuário
        if(agendamentoDetalhes.getAnimal() != null && agendamentoDetalhes.getAnimal().getId() != null) {
            Optional<Animal> animalOpt = animalRepository.findById(agendamentoDetalhes.getAnimal().getId());
            if (animalOpt.isEmpty() || !animalOpt.get().getUsuario().getId().equals(usuario.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("O novo animal especificado não pertence ao usuário.");
            }
            agendamentoExistente.setAnimal(animalOpt.get());
        }

        agendamentoExistente.setDataEntrada(agendamentoDetalhes.getDataEntrada());
        agendamentoExistente.setHoraEntrada(agendamentoDetalhes.getHoraEntrada());
        agendamentoExistente.setDataSaida(agendamentoDetalhes.getDataSaida());
        agendamentoExistente.setHoraSaida(agendamentoDetalhes.getHoraSaida());
        agendamentoExistente.setObservacoes(agendamentoDetalhes.getObservacoes());
        
        Agendamento agendamentoAtualizado = agendamentoRepository.save(agendamentoExistente);
        return ResponseEntity.ok(agendamentoAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarAgendamento(@PathVariable Integer id) {
        Usuario usuario = getAuthenticatedUser();
        Optional<Agendamento> agendamentoOpt = agendamentoRepository.findById(id);

        if (agendamentoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Agendamento agendamento = agendamentoOpt.get();
        if (usuario == null || !agendamento.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        agendamentoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
