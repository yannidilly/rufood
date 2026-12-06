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
package com.rufood.repository;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.util.LinhaArquivo;
import com.rufood.util.Validador;

public class UsuarioRepositorio extends RepositorioArquivoPorId<Usuario> {

    private static final String CLIENTE = "CLIENTE";
    private static final String RESTAURANTE = "RESTAURANTE";
    private static final String MOTOBOY = "MOTOBOY";

    public UsuarioRepositorio() {
        this(ArmazenamentoArquivo.caminhoPadrao("usuarios.csv"));
    }

    public UsuarioRepositorio(Path arquivo) {
        super(arquivo);
    }

    @Override
    protected int idDe(Usuario usuario) {
        return usuario.getId();
    }

    // Valida dados obrigatórios e impede gravar e-mail já usado por outro usuário
    @Override
    protected void validarAntesDeSalvar(Usuario usuario, List<Usuario> outros) throws PersistenciaException {
        try {
            Validador.validarPositivo(usuario.getId(), "ID do usuário");
            Validador.validarNome(usuario.getNome());
            Validador.validarObrigatorio(usuario.getEmail(), "E-mail");
        } catch (ValidacaoException e) {
            throw new PersistenciaException("Usuário inválido para persistência: " + e.getMessage(), e);
        }
        if (usuario.getEndereco() == null) {
            throw new PersistenciaException("Usuário inválido para persistência: o endereço é obrigatório.");
        }

        String email = usuario.getEmail().trim().toLowerCase();
        for (Usuario outro : outros) {
            if (outro.getEmail() != null
                    && outro.getEmail().trim().toLowerCase().equals(email)) {
                throw new PersistenciaException("Já existe um usuário com o e-mail " + usuario.getEmail() + ".");
            }
        }
    }

    // Além de ler, confere que não há id nem e-mail repetido, o que quebraria buscas e login
    @Override
    public List<Usuario> carregar() throws PersistenciaException {
        List<Usuario> usuarios = super.carregar();
        Set<Integer> ids = new HashSet<>();
        Set<String> emails = new HashSet<>();
        for (Usuario usuario : usuarios) {
            if (!ids.add(usuario.getId())) {
                throw new PersistenciaException(
                        "Arquivo " + getArquivo() + ": id de usuário repetido (" + usuario.getId() + ").");
            }
            String email = usuario.getEmail();
            if (email != null && !emails.add(email.trim().toLowerCase())) {
                throw new PersistenciaException(
                        "Arquivo " + getArquivo() + ": e-mail repetido (" + email + ").");
            }
        }
        return usuarios;
    }

    @Override
    protected String serializar(Usuario usuario) throws PersistenciaException {
        Endereco e = usuario.getEndereco();
        if (usuario instanceof Cliente) {
            Cliente c = (Cliente) usuario;
            return LinhaArquivo.montar(CLIENTE, c.getId(), c.getNome(), c.getEmail(),
                    c.getSenha(), e.getX(), e.getY(), c.getCpf(), c.getSaldo());
        }
        if (usuario instanceof Restaurante) {
            Restaurante r = (Restaurante) usuario;
            return LinhaArquivo.montar(RESTAURANTE, r.getId(), r.getNome(), r.getEmail(),
                    r.getSenha(), e.getX(), e.getY(), r.getCnpj(), r.getTipoComida(),
                    r.getHoraAbertura(), r.getHoraFechamento(), r.isAberto(), r.getLimitePedidos());
        }
        if (usuario instanceof Motoboy) {
            Motoboy m = (Motoboy) usuario;
            return LinhaArquivo.montar(MOTOBOY, m.getId(), m.getNome(), m.getEmail(),
                    m.getSenha(), e.getX(), e.getY(), m.getCpf(), m.getFreteMinimo(),
                    m.getVolumeMaximo(), m.isDisponivel());
        }
        throw new PersistenciaException(
                "Perfil sem formato de arquivo: " + usuario.getClass().getSimpleName());
    }

    @Override
    protected Usuario desserializar(String[] campos) throws PersistenciaException {
        String perfil = campos[0];
        int esperados = quantidadeDeCampos(perfil);
        if (campos.length != esperados) {
            throw new PersistenciaException("perfil " + perfil + " tem " + esperados
                    + " campos, encontrados " + campos.length);
        }

        int id = Integer.parseInt(campos[1]);
        String nome = campos[2];
        String email = campos[3];
        String senha = campos[4];
        try {
            Validador.validarPositivo(id, "ID do usuário");
            Validador.validarNome(nome);
            Validador.validarObrigatorio(email, "E-mail");
            Validador.validarObrigatorio(senha, "Senha");
        } catch (ValidacaoException e) {
            throw new PersistenciaException("usuário inválido no arquivo: " + e.getMessage(), e);
        }

        Endereco endereco = new Endereco(
                (int) Math.round(Double.parseDouble(campos[5])),
                (int) Math.round(Double.parseDouble(campos[6])));

        try {
            switch (perfil) {
                case CLIENTE:
                    return new Cliente(id, nome, email, senha, endereco,
                            campos[7], Double.parseDouble(campos[8]));
                case RESTAURANTE: {
                    String tipoComida = campos[8];
                    int horaAbertura = Integer.parseInt(campos[9]);
                    int horaFechamento = Integer.parseInt(campos[10]);
                    boolean aberto = lerBoolean(campos[11]);
                    int limitePedidos = Integer.parseInt(campos[12]);
                    Validador.validarObrigatorio(tipoComida, "Tipo de comida");
                    Validador.validarPositivo(limitePedidos, "Limite de pedidos");
                    return new Restaurante(id, nome, email, senha, endereco,
                            campos[7], tipoComida, horaAbertura, horaFechamento, aberto, limitePedidos);
                }
                case MOTOBOY: {
                    double freteMinimo = Double.parseDouble(campos[8]);
                    int volumeMaximo = Integer.parseInt(campos[9]);
                    boolean disponivel = lerBoolean(campos[10]);
                    Validador.validarPositivo(volumeMaximo, "Volume máximo");
                    return new Motoboy(id, nome, email, senha, endereco,
                            campos[7], freteMinimo, volumeMaximo, disponivel);
                }
                default:
                    throw new PersistenciaException("perfil de usuário desconhecido: " + perfil);
            }
        } catch (ValidacaoException e) {
            throw new PersistenciaException("usuário inválido no arquivo: " + e.getMessage(), e);
        }
    }

    private int quantidadeDeCampos(String perfil) throws PersistenciaException {
        switch (perfil) {
            case CLIENTE:
                return 9;
            case RESTAURANTE:
                return 13;
            case MOTOBOY:
                return 11;
            default:
                throw new PersistenciaException("perfil de usuário desconhecido: " + perfil);
        }
    }

    // Rígido de propósito: Boolean.parseBoolean aceitaria qualquer texto como "false"
    private boolean lerBoolean(String texto) throws PersistenciaException {
        if (texto.equals("true")) {
            return true;
        }
        if (texto.equals("false")) {
            return false;
        }
        throw new PersistenciaException("valor lógico inválido: \"" + texto + "\" (use true ou false)");
    }
}
