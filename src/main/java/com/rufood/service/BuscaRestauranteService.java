/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Restaurante;
import com.rufood.model.RestauranteConsultavel;
import com.rufood.model.Usuario;

public class BuscaRestauranteService {

    public static final String MENSAGEM_NENHUM_ENCONTRADO = "Nenhum restaurante encontrado";

    public enum CriterioBusca {
        NOME("Nome"),
        TIPO_COMIDA("Tipo de comida");

        private final String rotulo;

        CriterioBusca(String rotulo) {
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    // Desacopla a origem dos dados (arquivo ou memória) da lógica de busca.
    @FunctionalInterface
    public interface FonteRestaurantes {
        Collection<? extends RestauranteConsultavel> carregar() throws PersistenciaException;
    }

    public static final class ResultadoBusca {
        private final RestauranteConsultavel restaurante;
        private final boolean limiteAtingido;
        private final int pedidosEmPreparo;

        public ResultadoBusca(RestauranteConsultavel restaurante, int pedidosEmPreparo) {
            this.restaurante = Objects.requireNonNull(restaurante, "restaurante");
            this.pedidosEmPreparo = Math.max(0, pedidosEmPreparo);
            this.limiteAtingido = this.pedidosEmPreparo >= restaurante.getLimitePedidos();
        }

        public RestauranteConsultavel getRestaurante() {
            return restaurante;
        }

        public Restaurante getRestauranteSeDisponivel() {
            return restaurante instanceof Restaurante ? (Restaurante) restaurante : null;
        }

        public String getNome() {
            return restaurante.getNome();
        }

        public String getTipoComida() {
            return restaurante.getTipoComida();
        }

        public boolean isAberto() {
            return restaurante.isAberto();
        }

        public boolean isLimiteAtingido() {
            return limiteAtingido;
        }

        public int getPedidosEmPreparo() {
            return pedidosEmPreparo;
        }

        public String getSituacao() {
            if (!restaurante.isAberto()) {
                return "Fechado";
            }
            if (limiteAtingido) {
                return "Aberto (limite de pedidos atingido)";
            }
            return "Aberto";
        }

        @Override
        public String toString() {
            String nomeExibido = restaurante instanceof Avaliavel
                    ? Avaliavel.formatarNomeComMedia(getNome(), (Avaliavel) restaurante)
                    : getNome();
            return nomeExibido + " - " + getTipoComida() + " [" + getSituacao() + "]";
        }
    }

    public static final class RespostaBusca {
        private final List<ResultadoBusca> resultados;
        private final String mensagem;

        public RespostaBusca(List<ResultadoBusca> resultados, String mensagem) {
            this.resultados = resultados == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(resultados));
            this.mensagem = mensagem == null ? "" : mensagem;
        }

        public List<ResultadoBusca> getResultados() {
            return resultados;
        }

        public String getMensagem() {
            return mensagem;
        }

        public boolean isVazia() {
            return resultados.isEmpty();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof RespostaBusca)) {
                return false;
            }
            RespostaBusca that = (RespostaBusca) o;
            return Objects.equals(resultados, that.resultados) && Objects.equals(mensagem, that.mensagem);
        }

        @Override
        public int hashCode() {
            return Objects.hash(resultados, mensagem);
        }
    }

    public void validarAcessoCliente(Usuario usuario) throws ValidacaoException {
        if (!(usuario instanceof Cliente)) {
            throw new ValidacaoException("Apenas usuários com perfil Cliente podem buscar restaurantes.");
        }
    }

    // Aceita qualquer Collection de RestauranteConsultavel para não prender a busca
    // a uma lista concreta.
    public List<ResultadoBusca> buscar(
            Usuario usuario,
            Collection<? extends RestauranteConsultavel> restaurantes,
            String termo,
            CriterioBusca criterio,
            Map<Integer, Integer> pedidosEmPreparoPorRestaurante) throws ValidacaoException {
        validarAcessoCliente(usuario);
        if (criterio == null) {
            throw new ValidacaoException("Informe o critério de busca (nome ou tipo de comida).");
        }
        if (restaurantes == null) {
            return List.of();
        }

        String termoNormalizado = normalizar(termo);
        Map<Integer, Integer> contagens = pedidosEmPreparoPorRestaurante == null
                ? Map.of()
                : pedidosEmPreparoPorRestaurante;

        List<ResultadoBusca> encontrados = new ArrayList<>();
        for (RestauranteConsultavel restaurante : restaurantes) {
            if (restaurante == null) {
                continue;
            }
            String campo = criterio == CriterioBusca.NOME
                    ? restaurante.getNome()
                    : restaurante.getTipoComida();
            if (termoNormalizado.isEmpty() || normalizar(campo).contains(termoNormalizado)) {
                encontrados.add(new ResultadoBusca(restaurante, contarEmPreparo(restaurante, contagens)));
            }
        }
        return Collections.unmodifiableList(encontrados);
    }

    public List<ResultadoBusca> buscar(
            Usuario usuario,
            Collection<? extends RestauranteConsultavel> restaurantes,
            String termo,
            CriterioBusca criterio) throws ValidacaoException {
        return buscar(usuario, restaurantes, termo, criterio, Map.of());
    }

    public RespostaBusca buscarComMensagem(
            Usuario usuario,
            FonteRestaurantes fonte,
            String termo,
            CriterioBusca criterio,
            Map<Integer, Integer> pedidosEmPreparoPorRestaurante) throws ValidacaoException {
        validarAcessoCliente(usuario);
        try {
            Collection<? extends RestauranteConsultavel> restaurantes = fonte == null ? List.of() : fonte.carregar();
            List<ResultadoBusca> resultados = buscar(usuario, restaurantes, termo, criterio,
                    pedidosEmPreparoPorRestaurante);
            String mensagem = resultados.isEmpty() ? MENSAGEM_NENHUM_ENCONTRADO : "";
            return new RespostaBusca(resultados, mensagem);
        } catch (PersistenciaException e) {
            return new RespostaBusca(List.of(), "Não foi possível carregar os restaurantes: " + e.getMessage());
        }
    }

    // A contagem informada no mapa tem prioridade; sem ela, usa os pedidos em
    // preparo do próprio restaurante.
    private static int contarEmPreparo(RestauranteConsultavel restaurante, Map<Integer, Integer> contagens) {
        Integer informada = contagens.get(restaurante.getId());
        if (informada != null) {
            return informada;
        }
        if (restaurante instanceof Restaurante) {
            return ((Restaurante) restaurante).getPedidosEmPreparo();
        }
        return 0;
    }

    // Separa os acentos para comparar sem diferenciar maiúsculas nem acentuação.
    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return semAcentos.toLowerCase(Locale.ROOT);
    }
}
