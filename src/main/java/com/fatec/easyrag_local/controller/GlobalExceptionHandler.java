package com.fatec.easyrag_local.controller;

import com.fatec.easyrag_local.model.ResponseApi;
import dev.langchain4j.exception.LangChain4jException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ResourceAccessException.class, LangChain4jException.class})
    public ResponseEntity<ResponseApi<Void>> handleModelAccessException(RuntimeException exception) {
        logger.warn("Falha ao comunicar com o serviço de IA do Ollama.", exception);

        ResponseApi<Void> response = new ResponseApi<>(
                "Serviço de IA indisponível. Verifique se o Ollama está em execução.");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
