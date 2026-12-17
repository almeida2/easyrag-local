package com.fatec.easyrag_local.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicoDeRecuperacao {

    private Logger logger = LogManager.getLogger(this);

    private final ServicoDeIndexacao servicoDeIndexacao;
    private final ChatClient chatClient;

    public ServicoDeRecuperacao(
            ServicoDeIndexacao servicoDeIndexacao,
            ChatClient.Builder chatClientBuilder) {
        this.servicoDeIndexacao = servicoDeIndexacao;
        this.chatClient = chatClientBuilder.build();
    }

    public String buscarContexto(String pergunta) {
        logger.info(">>>>>> servico de recuperacao - busca por palavra chave iniciada");
        String query = pergunta.toLowerCase();
        List<String> documentosIndexados = servicoDeIndexacao.obterDocumentosIndexados();
        List<String> correspondencias = documentosIndexados.stream()
                .filter(documento -> {
                    for (String palavra : query.split(" ")) {
                        if (palavra.length() > 3 && documento.toLowerCase().contains(palavra)) {
                            return true;
                        }
                    }
                    return false;
                })
                .collect(Collectors.toList());

        if (correspondencias.isEmpty()) {
            return String.join("\n", documentosIndexados);
        }
        return String.join("\n", correspondencias);
    }

    public String responderComContexto(String pergunta) {
        logger.info(">>>>>> servico de recuperacao - geracao iniciada para pergunta: {}", pergunta);
        String contextoRecuperado = buscarContexto(pergunta);
        String templatePrompt = """
                Você é um assistente virtual prestativo e preciso.
                Utilize estritamente as informações fornecidas no bloco de contexto abaixo para responder à pergunta do usuário.
                Se a resposta não puder ser encontrada no contexto, diga apenas que não possui essa informação.

                [CONTEXTO]
                %s

                [PERGUNTA]
                %s

                [RESPOSTA]
                """
                .formatted(contextoRecuperado, pergunta);

        try {
            return chatClient.prompt()
                    .user(templatePrompt)
                    .call()
                    .content();
        } catch (Exception exception) {
            throw exception;
        }
    }
}
