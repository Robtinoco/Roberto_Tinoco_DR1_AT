package com.guilda.registro.domain.audit;

import com.guilda.registro.domain.audit.entity.StatusUsuario;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de unidade para o enum {@link StatusUsuario}.
 *
 * Verifica que o enum contém exatamente os valores esperados e que
 * o mapeamento JPA usa EnumType.STRING (preservando nomes como strings).
 *
 * Requisitos: 5.1, 5.4
 */
class StatusUsuarioTest {

    @Test
    void deveConterExatamenteOsTresValoresEsperados() {
        StatusUsuario[] valores = StatusUsuario.values();
        assertEquals(3, valores.length, "StatusUsuario deve ter exatamente 3 valores");
    }

    @Test
    void deveConterValorATIVO() {
        assertDoesNotThrow(() -> StatusUsuario.valueOf("ATIVO"),
                "StatusUsuario deve conter o valor ATIVO");
        assertEquals(StatusUsuario.ATIVO, StatusUsuario.valueOf("ATIVO"));
    }

    @Test
    void deveConterValorBLOQUEADO() {
        assertDoesNotThrow(() -> StatusUsuario.valueOf("BLOQUEADO"),
                "StatusUsuario deve conter o valor BLOQUEADO");
        assertEquals(StatusUsuario.BLOQUEADO, StatusUsuario.valueOf("BLOQUEADO"));
    }

    @Test
    void deveConterValorPENDENTE() {
        assertDoesNotThrow(() -> StatusUsuario.valueOf("PENDENTE"),
                "StatusUsuario deve conter o valor PENDENTE");
        assertEquals(StatusUsuario.PENDENTE, StatusUsuario.valueOf("PENDENTE"));
    }

    @Test
    void nomeDoEnumDeveSerIgualAoValorArmazenadoNoBanco() {
        // EnumType.STRING garante que o nome() do enum é o que vai para o banco
        // Verificamos que name() retorna exatamente as strings esperadas
        assertEquals("ATIVO", StatusUsuario.ATIVO.name());
        assertEquals("BLOQUEADO", StatusUsuario.BLOQUEADO.name());
        assertEquals("PENDENTE", StatusUsuario.PENDENTE.name());
    }

    @Test
    void campoStatusEmUsuarioDeveUsarEnumeratedString() throws NoSuchFieldException {
        // Verifica que o campo 'status' em Usuario.java está anotado com @Enumerated(EnumType.STRING)
        Field statusField = com.guilda.registro.domain.audit.entity.Usuario.class.getDeclaredField("status");
        Enumerated enumerated = statusField.getAnnotation(Enumerated.class);

        assertNotNull(enumerated, "Campo 'status' deve ter a anotação @Enumerated");
        assertEquals(EnumType.STRING, enumerated.value(),
                "Campo 'status' deve usar EnumType.STRING para preservar nomes como strings no banco");
    }

    @Test
    void naoDeveAceitarValorInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> StatusUsuario.valueOf("INATIVO"),
                "StatusUsuario não deve aceitar o valor 'INATIVO'");
    }
}
