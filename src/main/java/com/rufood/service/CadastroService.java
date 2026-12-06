package com.rufood.service;

import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.util.Validador;

public class CadastroService {
    private List<Usuario> usuarios;
    private Repositorio<Usuario> repositorio;

    public CadastroService(List<Usuario> usuarios) {
        this(usuarios, null);
    }

    public CadastroService(List<Usuario> usuarios, Repositorio<Usuario> repositorio) {
        this.usuarios = usuarios;
        this.repositorio = repositorio;
    }

    private void validarFormatoEmail(String email) throws ValidacaoException {
        if (email == null || !email.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")) {
            throw new ValidacaoException("Informe um e-mail válido.");
        }
    }

    private void validarEmailUnico(String email) throws ValidacaoException {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new ValidacaoException("Já existe uma conta com este email!");
            }
        }
    }

    private int proximoId() throws PersistenciaException {
        int maiorId = 0;
        for (Usuario u : usuarios) {
            if (u.getId() > maiorId) {
                maiorId = u.getId();
            }
        }
        if (repositorio != null) {
            for (Usuario u : repositorio.listar()) {
                if (u.getId() > maiorId) {
                    maiorId = u.getId();
                }
            }
        }
        return maiorId + 1;
    }

    private <T extends Usuario> T registrar(T usuario) throws PersistenciaException {
        if (repositorio != null) {
            repositorio.salvar(usuario);
        }
        usuarios.add(usuario);
        return usuario;
    }

    public Cliente cadastrarCliente(String nome, String email, String senha, Endereco endereco, String cpf)
            throws ValidacaoException, PersistenciaException {
        // Validar os campos (se algum estiver errado, lança ValidacaoException e para
        // aqui)
        Validador.validarNome(nome);
        validarFormatoEmail(email);
        Validador.validarObrigatorio(senha, "Senha");
        Validador.validarCpf(cpf);

        // conferir se o e-mail já está em uso
        validarEmailUnico(email);

        Cliente cliente = new Cliente(proximoId(), nome, email, senha, endereco, cpf, 0);
        return registrar(cliente);
    }

    public Restaurante cadastrarRestaurante(String nome, String email, String senha, Endereco endereco,
            String cnpj, String tipoComida, int horaAbertura, int horaFechamento, int limitePedidos)
            throws ValidacaoException, PersistenciaException {
        // Validar os campos (se algum estiver errado, lança ValidacaoException e para
        // aqui)
        Validador.validarNome(nome);
        validarFormatoEmail(email);
        Validador.validarObrigatorio(senha, "Senha");
        Validador.validarCnpj(cnpj);
        Validador.validarObrigatorio(tipoComida, "Tipo de comida");
        Validador.validarPositivo(limitePedidos, "Máximo de pedidos em preparo");
        if (horaAbertura < 0 || horaAbertura > 23 || horaFechamento < 0 || horaFechamento > 23) {
            throw new ValidacaoException("Informe uma hora inteira de 0 a 23, por exemplo 22.");
        }

        // conferir se o e-mail já está em uso
        validarEmailUnico(email);

        Restaurante restaurante = new Restaurante(proximoId(), nome, email, senha, endereco, cnpj, tipoComida,
                horaAbertura, horaFechamento, false, limitePedidos);
        return registrar(restaurante);
    }

    public Motoboy cadastrarMotoboy(String nome, String email, String senha, Endereco endereco,
            String cpf, double freteMinimo, int volumeMaximo) throws ValidacaoException, PersistenciaException {
        // Validar os campos (se algum estiver errado, lança ValidacaoException e para
        // aqui)
        Validador.validarNome(nome);
        validarFormatoEmail(email);
        Validador.validarObrigatorio(senha, "Senha");
        Validador.validarCpf(cpf);
        Validador.validarPositivo(volumeMaximo, "Volume máximo");

        // conferir se o e-mail já está em uso
        validarEmailUnico(email);

        Motoboy motoboy = new Motoboy(proximoId(), nome, email, senha, endereco, cpf, freteMinimo, volumeMaximo,
                false);
        return registrar(motoboy);
    }

}
