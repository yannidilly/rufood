package com.rufood.exception;

// Exception porque é necessário fazer o tratamento em código, é uma ação esperada que o usuário tente fazer
public class ItemInvalidoException extends Exception {
  public ItemInvalidoException() {
    super("Esse produto não está disponível para esse restaurante");
  }
}
