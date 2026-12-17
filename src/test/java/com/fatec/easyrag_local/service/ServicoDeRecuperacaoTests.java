package com.fatec.easyrag_local.service;

import org.junit.jupiter.api.Test;
import dev.langchain4j.model.chat.ChatModel;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.anyString;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoDeRecuperacaoTests {

    private final ServicoDeRecuperacao servicoDeRecuperacao = criarServicoDeRecuperacao();

    private static ServicoDeRecuperacao criarServicoDeRecuperacao() {
        return new ServicoDeRecuperacao(new ServicoDeIndexacao(), mock(ChatModel.class));
    }

    @Test
    void retornaSomenteDocumentosCorrespondentes() {
        String contexto = servicoDeRecuperacao.buscarContexto("política de reembolso");

        assertEquals(
                "A política de reembolso da XYZ permite cancelamentos com estorno total em até 15 dias após a compra.",
                contexto);
    }

    @Test
    void trataAcentosEPontuacaoAoEncontrarDocumento() {
        String contexto = servicoDeRecuperacao.buscarContexto("Qual é a POLÍTICA de reembolso da XYZ?");

        assertEquals(
                "A política de reembolso da XYZ permite cancelamentos com estorno total em até 15 dias após a compra.",
                contexto);
    }

    @Test
    void retornaContextoVazioQuandoNaoHaCorrespondencias() {
        String contexto = servicoDeRecuperacao.buscarContexto("assunto desconhecido");

        assertEquals("", contexto);
    }

    @Test
    void retornaFallbackSemConsultarModeloQuandoNaoHaContexto() {
        ChatModel chatModel = mock(ChatModel.class);
        ServicoDeRecuperacao servico = new ServicoDeRecuperacao(
                new ServicoDeIndexacao(), chatModel);

        assertEquals(
                "Não possui essa informação.",
                servico.responderComContexto("qual a capital da França?"));
        verifyNoInteractions(chatModel);
    }

    @Test
    void enviaContextoRelevanteEPropagaRespostaDoModelo() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.chat(anyString())).thenReturn("A empresa permite reembolso em até 15 dias.");
        ServicoDeRecuperacao servico = new ServicoDeRecuperacao(
                new ServicoDeIndexacao(), chatModel);
        String pergunta = "Qual é a política de reembolso da empresa XYZ?";

        String resposta = servico.responderComContexto(pergunta);

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(chatModel).chat(prompt.capture());
        assertTrue(prompt.getValue().contains(pergunta));
        assertTrue(prompt.getValue().contains(
                "A política de reembolso da XYZ permite cancelamentos com estorno total em até 15 dias após a compra."));
        assertEquals("A empresa permite reembolso em até 15 dias.", resposta);
    }

    @Test
    void propagaResourceAccessExceptionQuandoChatModelFalha() {
        ChatModel chatModel = mock(ChatModel.class);

        ResourceAccessException causa = new ResourceAccessException("Connection refused");
        when(chatModel.chat(anyString())).thenThrow(causa);

        ServicoDeRecuperacao servico = new ServicoDeRecuperacao(
                new ServicoDeIndexacao(), chatModel);

        ResourceAccessException exception = assertThrows(
                ResourceAccessException.class,
                () -> servico.responderComContexto("política de reembolso"));

        assertEquals(causa, exception);
    }
}
