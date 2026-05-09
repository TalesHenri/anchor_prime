package com.portaldemo.repository;

import com.portaldemo.model.Proposta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // Diz ao Spring que esta interface acessa o banco de dados
public interface PropostaRepository extends JpaRepository<Proposta, Long> {
    // Ao estender JpaRepository, você ganha de graça os métodos:
    // save(), findAll(), findById(), deleteById()
}


