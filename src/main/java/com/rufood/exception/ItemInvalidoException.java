package com.rufood.exception;

public class ItemInvalidoException extends RuntimeException {
  public ItemInvalidoException() {
    super("Esse produto não está disponível para esse restaurante");
  }
}
