package com.fatec.easyrag_local.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServicoDeIndexacaoTests {

    private final ServicoDeIndexacao servicoDeIndexacao = new ServicoDeIndexacao();

    @Test
    void carregaDocumentosNaBaseDeConhecimento() {
        assertEquals(4, servicoDeIndexacao.obterDocumentosIndexados().size());
    }
}
