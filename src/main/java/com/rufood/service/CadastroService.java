package com.rufood.service;

import java.util.List;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.util.Validador;

public class CadastroService {
    private List<Usuario> usuarios;

    public CadastroService(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    private void validarEmailUnico(String email) throws ValidacaoException {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new ValidacaoException("Já existe uma conta com este email!");
            }
        }
    }

    public Cliente cadastrarCliente(String nome, String email, String senha, Endereco endereco, String cpf)
            throws ValidacaoException {
        // Validar os campos (se algum estiver errado, lança ValidacaoException e para
        // aqui)
        Validador.validarNome(nome);
        Validador.validarObrigatorio(email, "E-mail");
        Validador.validarObrigatorio(senha, "Senha");
        Validador.validarCpf(cpf);

        // conferir se o e-mail já está em uso
        validarEmailUnico(email);

        Cliente cliente = new Cliente(nome, email, senha, endereco, cpf, 0);
        usuarios.add(cliente);

        return cliente;
    }

    public Restaurante cadastrarRestaurante(String nome, String email, String senha, Endereco endereco,
            String cnpj, String tipoComida, int horaAbertura, int horaFechamento, int limitePedidos)
            throws ValidacaoException {
        // Validar os campos (se algum estiver errado, lança ValidacaoException e para
        // aqui)
        Validador.validarNome(nome);
        Validador.validarObrigatorio(email, "E-mail");
        Validador.validarObrigatorio(senha, "Senha");
        Validador.validarCnpj(cnpj);
        Validador.validarObrigatorio(tipoComida, "Tipo de comida");
        Validador.validarPositivo(limitePedidos, "Limite de pedidos");

        // conferir se o e-mail já está em uso
        validarEmailUnico(email);

        Restaurante restaurante = new Restaurante(nome, email, senha, endereco, cnpj, tipoComida, horaAbertura,
                horaFechamento, false, limitePedidos);
        usuarios.add(restaurante);

        return restaurante;
    }

    public Motoboy cadastrarMotoboy(String nome, String email, String senha, Endereco endereco,
            String cpf, double freteMinimo, int volumeMaximo) throws ValidacaoException {
        // Validar os campos (se algum estiver errado, lança ValidacaoException e para
        // aqui)
        Validador.validarNome(nome);
        Validador.validarObrigatorio(email, "E-mail");
        Validador.validarObrigatorio(senha, "Senha");
        Validador.validarCpf(cpf);
        Validador.validarPositivo(volumeMaximo, "Volume máximo");

        // conferir se o e-mail já está em uso
        validarEmailUnico(email);

        Motoboy motoboy = new Motoboy(nome, email, senha, endereco, cpf, freteMinimo, volumeMaximo, false);
        usuarios.add(motoboy);

        return motoboy;
    }

}
