package com.rufood.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;

// Testes do DOM-10. Sem lambda: cada caso inválido usa try/catch + fail(), como visto em aula.
class ValidadorTest {

    // ---------- campos obrigatórios ----------

    @Test
    void campoPreenchidoPassa() throws ValidacaoException {
        Validador.validarObrigatorio("ana@email.com", "E-mail");
    }

    @Test
    void campoVazioLancaExcecaoComNomeDoCampo() {
        try {
            Validador.validarObrigatorio("", "E-mail");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("O campo E-mail é obrigatório.", e.getMessage());
        }
    }

    @Test
    void campoSoComEspacosLancaExcecao() {
        try {
            Validador.validarObrigatorio("    ", "Senha");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            // esperado
        }
    }

    @Test
    void campoNuloLancaExcecao() {
        try {
            Validador.validarObrigatorio(null, "Nome");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            // esperado
        }
    }

    // ---------- nome ----------

    @Test
    void nomeComMaisDeUmCaracterePassa() throws ValidacaoException {
        Validador.validarNome("Ana");
    }

    @Test
    void nomeComUmCaractereLancaExcecao() {
        try {
            Validador.validarNome("A");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("O nome deve ter mais de um caractere.", e.getMessage());
        }
    }

    // ---------- preços e quantidades positivos ----------

    @Test
    void precoPositivoPassa() throws ValidacaoException {
        Validador.validarPositivo(29.90, "Preço");
    }

    @Test
    void precoZeroLancaExcecao() {
        try {
            Validador.validarPositivo(0.0, "Preço");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("O campo Preço deve ser maior que zero.", e.getMessage());
        }
    }

    @Test
    void quantidadeNegativaLancaExcecao() {
        try {
            Validador.validarPositivo(-1, "Quantidade");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            // esperado
        }
    }

    // ---------- CPF ----------

    @Test
    void cpfValidoComOuSemPontuacaoPassa() throws ValidacaoException {
        Validador.validarCpf("529.982.247-25");
        Validador.validarCpf("52998224725");
    }

    @Test
    void cpfComDigitoVerificadorErradoLancaExcecao() {
        try {
            Validador.validarCpf("529.982.247-24");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("CPF inválido.", e.getMessage());
        }
    }

    @Test
    void cpfComTodosOsDigitosIguaisLancaExcecao() {
        try {
            Validador.validarCpf("111.111.111-11");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            // esperado
        }
    }

    @Test
    void cpfComTamanhoErradoLancaExcecao() {
        try {
            Validador.validarCpf("123");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            // esperado
        }
    }

    // ---------- CNPJ ----------

    @Test
    void cnpjValidoPassa() throws ValidacaoException {
        Validador.validarCnpj("11.222.333/0001-81");
    }

    @Test
    void cnpjComDigitoVerificadorErradoLancaExcecao() {
        try {
            Validador.validarCnpj("11.222.333/0001-80");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("CNPJ inválido.", e.getMessage());
        }
    }
}
