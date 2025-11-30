package com.hospitalvet.backend.controller;

import com.hospitalvet.backend.model.Agendamento;
import com.hospitalvet.backend.model.Pagamento;
import com.hospitalvet.backend.model.Usuario;
import com.hospitalvet.backend.repository.AgendamentoRepository;
import com.hospitalvet.backend.repository.PagamentoRepository;
import com.hospitalvet.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private ResponseEntity<?> verificarProprietario(Integer idRecurso, java.util.function.Function<Integer, Optional<?>> finder) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String emailUsuarioAutenticado = authentication.getName();

        Usuario usuarioAutenticado = usuarioRepository.findByEmail(emailUsuarioAutenticado).orElse(null);
        if (usuarioAutenticado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não encontrado.");
        }

        Optional<?> recursoOpt = finder.apply(idRecurso);
        if (recursoOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recurso não encontrado.");
        }

        Integer idUsuarioDoRecurso = null;
        Object recurso = recursoOpt.get();
        if (recurso instanceof Pagamento) {
            idUsuarioDoRecurso = ((Pagamento) recurso).getAgendamento().getUsuario().getId();
        } else if (recurso instanceof Agendamento) {
            idUsuarioDoRecurso = ((Agendamento) recurso).getUsuario().getId();
        }

        if (!usuarioAutenticado.getId().equals(idUsuarioDoRecurso)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Acesso negado.");
        }

        return null;
    }

    @GetMapping
    public ResponseEntity<?> listarPagamentosDoUsuario() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String emailUsuarioAutenticado = authentication.getName();
        
        Usuario usuario = usuarioRepository.findByEmail(emailUsuarioAutenticado).orElse(null);
        if (usuario == null) {
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não encontrado.");
        }

        List<Agendamento> agendamentos = agendamentoRepository.findByUsuario(usuario);
        List<Pagamento> pagamentos = agendamentos.stream()
            .flatMap(agendamento -> pagamentoRepository.findByAgendamentoId(agendamento.getId()).stream())
            .collect(Collectors.toList());

        return ResponseEntity.ok(pagamentos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obterPagamentoPorId(@PathVariable Integer id) {
        ResponseEntity<?> erro = verificarProprietario(id, idRecurso -> pagamentoRepository.findById(idRecurso).map(p -> p));
        if (erro != null) return erro;

        return ResponseEntity.ok(pagamentoRepository.findById(id).get());
    }


    @GetMapping("/agendamento/{idAgendamento}")
    public ResponseEntity<?> listarPorAgendamento(@PathVariable Integer idAgendamento) {
        ResponseEntity<?> erro = verificarProprietario(idAgendamento, idRecurso -> agendamentoRepository.findById(idRecurso).map(a -> a));
        if (erro != null) return erro;
        
        return ResponseEntity.ok(pagamentoRepository.findByAgendamentoId(idAgendamento));
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Pagamento pagamento) {
        if (pagamento.getAgendamento() == null || pagamento.getAgendamento().getId() == null) {
            return ResponseEntity.badRequest().body("Agendamento inválido.");
        }

        Integer idAgendamento = pagamento.getAgendamento().getId();
        ResponseEntity<?> erro = verificarProprietario(idAgendamento, idRecurso -> agendamentoRepository.findById(idRecurso).map(a -> a));
        if (erro != null) return erro;

        pagamento.setAgendamento(agendamentoRepository.findById(idAgendamento).get());

        Pagamento salvo = pagamentoRepository.save(pagamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable Integer id) {
        ResponseEntity<?> erro = verificarProprietario(id, idRecurso -> pagamentoRepository.findById(idRecurso).map(p -> p));
        if (erro != null) return erro;

        pagamentoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
