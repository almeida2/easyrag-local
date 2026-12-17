package com.fatec.easyrag_local.controller;

import com.fatec.easyrag_local.model.PerguntaRequest;
import com.fatec.easyrag_local.model.ResponseApi;
import com.fatec.easyrag_local.service.ServicoDeRecuperacao;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final ServicoDeRecuperacao servicoDeRecuperacao;

    public RagController(ServicoDeRecuperacao servicoDeRecuperacao) {
        this.servicoDeRecuperacao = servicoDeRecuperacao;
    }

    @PostMapping("/api/perguntar")
    public ResponseEntity<ResponseApi<String>> perguntar(@RequestBody PerguntaRequest request) {
        String resposta = servicoDeRecuperacao.responderComContexto(request.getPerguntar());
        ResponseApi<String> response = new ResponseApi<>(resposta, "Operação realizada com sucesso.");
        return ResponseEntity.ok(response);
    }
}
