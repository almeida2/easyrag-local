package com.fatec.easyrag_local.controller;

import com.fatec.easyrag_local.model.ResponseApi;
import dev.langchain4j.exception.LangChain4jException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void retorna503QuandoServicoDeIaEstaIndisponivel() {
        ResponseEntity<ResponseApi<Void>> response = exceptionHandler.handleModelAccessException(
                new ResourceAccessException("Connection refused"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("error", response.getBody().getStatus());
        assertEquals(
                "Serviço de IA indisponível. Verifique se o Ollama está em execução.",
                response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void retorna503QuandoModeloLangChain4jFalha() {
        ResponseEntity<ResponseApi<Void>> response = exceptionHandler.handleModelAccessException(
                new LangChain4jException("Connection refused"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals(
                "Serviço de IA indisponível. Verifique se o Ollama está em execução.",
                response.getBody().getMessage());
    }
}
