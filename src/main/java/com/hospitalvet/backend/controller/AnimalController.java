package com.hospitalvet.backend.controller;

import com.hospitalvet.backend.model.Animal;
import com.hospitalvet.backend.model.Usuario;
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
@RequestMapping("/animais")
public class AnimalController {

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return usuarioRepository.findByEmail(email).orElse(null);
    }

    @GetMapping
    public ResponseEntity<List<Animal>> listarAnimaisDoUsuario() {
        Usuario usuario = getAuthenticatedUser();
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(animalRepository.findByUsuario(usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Animal> obterAnimalPorId(@PathVariable Integer id) {
        Usuario usuario = getAuthenticatedUser();
        Optional<Animal> animalOpt = animalRepository.findById(id);

        if (animalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Animal animal = animalOpt.get();
        if (usuario == null || !animal.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(animal);
    }

    @PostMapping
    public ResponseEntity<Animal> cadastrar(@RequestBody Animal animal) {
        Usuario usuario = getAuthenticatedUser();
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        animal.setUsuario(usuario);
        Animal animalSalvo = animalRepository.save(animal);
        return ResponseEntity.status(HttpStatus.CREATED).body(animalSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Animal> atualizar(@PathVariable Integer id, @RequestBody Animal animalDetalhes) {
        Usuario usuario = getAuthenticatedUser();
        Optional<Animal> animalOpt = animalRepository.findById(id);

        if (animalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Animal animalExistente = animalOpt.get();
        if (usuario == null || !animalExistente.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        animalExistente.setNome(animalDetalhes.getNome());
        animalExistente.setEspecie(animalDetalhes.getEspecie());
        animalExistente.setRaca(animalDetalhes.getRaca());
        animalExistente.setIdade(animalDetalhes.getIdade());
        animalExistente.setHistoricoSaude(animalDetalhes.getHistoricoSaude());
        
        Animal animalAtualizado = animalRepository.save(animalExistente);
        return ResponseEntity.ok(animalAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        Usuario usuario = getAuthenticatedUser();
        Optional<Animal> animalOpt = animalRepository.findById(id);

        if (animalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Animal animal = animalOpt.get();
        if (usuario == null || !animal.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        animalRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
