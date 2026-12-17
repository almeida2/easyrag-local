package com.fatec.easyrag_local.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.anyString;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoDeRecuperacaoTests {

    private final ServicoDeRecuperacao servicoDeRecuperacao = criarServicoDeRecuperacao();

    private static ServicoDeRecuperacao criarServicoDeRecuperacao() {
        ChatClient.Builder chatClientBuilder = mock(ChatClient.Builder.class);
        when(chatClientBuilder.build()).thenReturn(mock(ChatClient.class));
        return new ServicoDeRecuperacao(new ServicoDeIndexacao(), chatClientBuilder);
    }

    @Test
    void retornaSomenteDocumentosCorrespondentes() {
        String contexto = servicoDeRecuperacao.buscarContexto("política de reembolso");

        assertEquals(
                "A política de reembolso da XYZ permite cancelamentos com estorno total em até 15 dias após a compra.",
                contexto);
    }

    @Test
    void retornaTodaBaseQuandoNaoHaCorrespondencias() {
        String contexto = servicoDeRecuperacao.buscarContexto("assunto desconhecido");

        assertTrue(contexto.contains("A empresa XYZ foi fundada em 2010"));
        assertTrue(contexto.contains("O suporte técnico da XYZ"));
    }

    @Test
    void relancaResourceAccessExceptionComContextoQuandoChatClientFalha() {
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        ChatClient.Builder chatClientBuilder = mock(ChatClient.Builder.class);
        when(chatClientBuilder.build()).thenReturn(chatClient);

        ResourceAccessException causa = new ResourceAccessException("Connection refused");
        when(chatClient.prompt().user(anyString()).call().content()).thenThrow(causa);

        ServicoDeRecuperacao servico = new ServicoDeRecuperacao(
                new ServicoDeIndexacao(), chatClientBuilder);

        ResourceAccessException exception = assertThrows(
                ResourceAccessException.class,
                () -> servico.responderComContexto("pergunta"));

        assertEquals(causa, exception);
    }
}
