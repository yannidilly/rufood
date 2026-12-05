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
package com.rufood.util;

import java.util.ArrayList;
import java.util.List;

public final class LinhaArquivo {

    public static final char SEPARADOR = ';';
    private static final char ESCAPE = '\\';

    private LinhaArquivo() {
    }

    // Junta os campos em uma linha; null vira campo vazio
    public static String montar(Object... campos) {
        StringBuilder linha = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                linha.append(SEPARADOR);
            }
            linha.append(escapar(campos[i] == null ? "" : campos[i].toString()));
        }
        return linha.toString();
    }

    // Separa uma linha nos campos originais, desfazendo o escape
    public static String[] dividir(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean escapando = false;

        for (char c : linha.toCharArray()) {
            if (escapando) {
                atual.append(c == 'n' ? '\n' : c == 'r' ? '\r' : c);
                escapando = false;
            } else if (c == ESCAPE) {
                escapando = true;
            } else if (c == SEPARADOR) {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        if (escapando) {
            atual.append(ESCAPE); // barra solta no fim da linha é tratada como texto
        }
        campos.add(atual.toString());
        return campos.toArray(new String[0]);
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
