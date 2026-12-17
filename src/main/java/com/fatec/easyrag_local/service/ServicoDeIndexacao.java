package com.fatec.easyrag_local.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicoDeIndexacao {

    private Logger logger = LogManager.getLogger(this);

    // Base de conhecimento em memória, usada como representação da indexação neste exemplo.
    private final List<String> baseDeConhecimento = List.of(
            "A empresa XYZ foi fundada em 2010 por dois engenheiros de software em São Paulo.",
            "O produto principal da XYZ se chama CodeMaster, um assistente de IA focado em refatoração de código legado.",
            "A política de reembolso da XYZ permite cancelamentos com estorno total em até 15 dias após a compra.",
            "O suporte técnico da XYZ atende de segunda a sexta-feira, das 09:00 às 18:00, via chat oficial.");

    public ServicoDeIndexacao() {
        logger.info(">>>>>> servico de indexacao - {} documentos carregados", baseDeConhecimento.size());
    }

    public List<String> obterDocumentosIndexados() {
        return baseDeConhecimento;
    }
}
