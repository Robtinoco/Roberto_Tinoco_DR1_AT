package com.guilda.registro.web.controller;

import com.guilda.registro.domain.operacoes.entity.PainelTaticoMissao;
import com.guilda.registro.domain.operacoes.service.PainelTaticoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/missoes")
public class PainelTaticoController {

    private final PainelTaticoService painelTaticoService;

    public PainelTaticoController(PainelTaticoService painelTaticoService) {
        this.painelTaticoService = painelTaticoService;
    }

    @GetMapping("/top15dias")
    public List<PainelTaticoMissao> getTopMissoes() {
        return painelTaticoService.getTopMissoesUltimos15Dias();
    }
}
