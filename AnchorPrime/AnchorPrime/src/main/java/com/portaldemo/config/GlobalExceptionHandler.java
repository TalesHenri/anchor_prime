package com.portaldemo.config;

import com.portaldemo.dto.ErroResposta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice // diz que esta classe vigia todos os Controllers
public class GlobalExceptionHandler {

    //Sempre que um "RuntimeException" acontecer, este metodo é chamado
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErroResposta> tratarErroDeNegocio(RuntimeException ex) {

        //Criamos o nosso molde com a mensagem que veio do Service
        ErroResposta erro = new ErroResposta(ex.getMessage(), HttpStatus.NOT_FOUND.value());

        // Retornamos o erro em formato JSON com o código 404 (Não Encontrado)
        return new ResponseEntity<>(erro, HttpStatus.NOT_FOUND);
    }
}



