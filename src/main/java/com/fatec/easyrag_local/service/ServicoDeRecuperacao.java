package com.fatec.easyrag_local.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ServicoDeRecuperacao {

    private static final String RESPOSTA_SEM_INFORMACAO = "Não possui essa informação.";
    private static final Set<String> PALAVRAS_IGNORADAS = Set.of(
            "a", "ao", "aos", "as", "com", "da", "das", "de", "do", "dos",
            "e", "em", "foi", "na", "nas", "no", "nos", "o", "os", "para",
            "por", "qual", "quando", "que", "um", "uma");

    private Logger logger = LogManager.getLogger(this);

    private final ServicoDeIndexacao servicoDeIndexacao;
    private final ChatModel chatModel;

    public ServicoDeRecuperacao(
            ServicoDeIndexacao servicoDeIndexacao,
            ChatModel chatModel) {
        this.servicoDeIndexacao = servicoDeIndexacao;
        this.chatModel = chatModel;
    }

    public String buscarContexto(String pergunta) {
        logger.info(">>>>>> servico de recuperacao - busca por palavra chave iniciada");
        Set<String> termosPergunta = extrairTermos(pergunta);
        if (termosPergunta.isEmpty()) {
            return "";
        }

        int maiorPontuacao = 0;
        List<String> documentosMaisRelevantes = new ArrayList<>();
        for (String documento : servicoDeIndexacao.obterDocumentosIndexados()) {
            Set<String> termosDocumento = extrairTermos(documento);
            int pontuacao = (int) termosPergunta.stream().filter(termosDocumento::contains).count();
            if (pontuacao > maiorPontuacao) {
                maiorPontuacao = pontuacao;
                documentosMaisRelevantes.clear();
                documentosMaisRelevantes.add(documento);
            } else if (pontuacao > 0 && pontuacao == maiorPontuacao) {
                documentosMaisRelevantes.add(documento);
            }
        }

        return String.join("\n", documentosMaisRelevantes);
    }

    public String responderComContexto(String pergunta) {
        logger.info(">>>>>> servico de recuperacao - geracao iniciada para pergunta: {}", pergunta);
        String contextoRecuperado = buscarContexto(pergunta);
        if (contextoRecuperado.isBlank()) {
            return RESPOSTA_SEM_INFORMACAO;
        }

        String templatePrompt = """
                Com base no texto a seguir, responda à pergunta do usuário em português, de forma direta.

                Texto:
                %s

                Pergunta:
                %s

                Resposta:
                """
                .formatted(contextoRecuperado, pergunta);

        return chatModel.chat(templatePrompt);
    }

    private Set<String> extrairTermos(String texto) {
        String normalizado = Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim();

        if (normalizado.isEmpty()) {
            return Set.of();
        }

        return Arrays.stream(normalizado.split("\\s+"))
                .filter(termo -> termo.length() > 2 && !PALAVRAS_IGNORADAS.contains(termo))
                .collect(Collectors.toSet());
    }
}
