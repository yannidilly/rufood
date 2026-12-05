package com.rufood.repository;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.util.LinhaArquivo;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UsuarioRepositorio extends RepositorioArquivoPorId<Usuario> {

    private static final String CLIENTE = "CLIENTE";
    private static final String RESTAURANTE = "RESTAURANTE";
    private static final String MOTOBOY = "MOTOBOY";

    public UsuarioRepositorio() {
        this(Path.of("data", "usuarios.csv"));
    }

    public UsuarioRepositorio(Path arquivo) {
        super(arquivo);
    }

    @Override
    protected int idDe(Usuario usuario) {
        return usuario.getId();
    }

    // Impede gravar um e-mail já usado por outro usuário, o que deixaria o arquivo impossível de ler
    @Override
    protected void validarAntesDeSalvar(Usuario usuario, List<Usuario> outros) throws PersistenciaException {
        String email = usuario.getEmail();
        if (email == null) {
            return;
        }
        for (Usuario outro : outros) {
            if (outro.getEmail() != null
                    && outro.getEmail().trim().toLowerCase().equals(email.trim().toLowerCase())) {
                throw new PersistenciaException("Já existe um usuário com o e-mail " + email + ".");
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
    protected String serializar(Usuario usuario) {
        Endereco e = usuario.getEndereco();
        return switch (usuario) {
            case Cliente c -> LinhaArquivo.montar(CLIENTE, c.getId(), c.getNome(), c.getEmail(),
                    c.getSenha(), e.getX(), e.getY(), c.getCpf(), c.getSaldo());
            case Restaurante r -> LinhaArquivo.montar(RESTAURANTE, r.getId(), r.getNome(), r.getEmail(),
                    r.getSenha(), e.getX(), e.getY(), r.getCnpj(), r.getTipoComida(),
                    r.getHoraAbertura(), r.getHoraFechamento(), r.isAberto(), r.getLimitePedidos());
            case Motoboy m -> LinhaArquivo.montar(MOTOBOY, m.getId(), m.getNome(), m.getEmail(),
                    m.getSenha(), e.getX(), e.getY(), m.getCpf(), m.getFreteMinimo(),
                    m.getVolumeMaximo(), m.isDisponivel());
            default -> throw new IllegalArgumentException(
                    "Perfil sem formato de arquivo: " + usuario.getClass().getSimpleName());
        };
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
        Endereco endereco = new Endereco(
                (int) Math.round(Double.parseDouble(campos[5])),
                (int) Math.round(Double.parseDouble(campos[6])));

        return switch (perfil) {
            case CLIENTE -> new Cliente(id, nome, email, senha, endereco,
                    campos[7], Double.parseDouble(campos[8]));
            case RESTAURANTE -> new Restaurante(id, nome, email, senha, endereco,
                    campos[7], campos[8], Integer.parseInt(campos[9]), Integer.parseInt(campos[10]),
                    lerBoolean(campos[11]), Integer.parseInt(campos[12]));
            case MOTOBOY -> new Motoboy(id, nome, email, senha, endereco,
                    campos[7], Double.parseDouble(campos[8]), Integer.parseInt(campos[9]),
                    lerBoolean(campos[10]));
            default -> throw new PersistenciaException("perfil de usuário desconhecido: " + perfil);
        };
    }

    private int quantidadeDeCampos(String perfil) throws PersistenciaException {
        return switch (perfil) {
            case CLIENTE -> 9;
            case RESTAURANTE -> 13;
            case MOTOBOY -> 11;
            default -> throw new PersistenciaException("perfil de usuário desconhecido: " + perfil);
        };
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