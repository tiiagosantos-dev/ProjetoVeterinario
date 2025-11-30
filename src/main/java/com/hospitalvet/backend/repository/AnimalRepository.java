package com.hospitalvet.backend.repository;

import com.hospitalvet.backend.model.Animal;
import com.hospitalvet.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {
    List<Animal> findByUsuario(Usuario usuario);
}
