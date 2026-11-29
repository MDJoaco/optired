package me.jdelg.generadorrutas.consola;

public interface Comando {
    String nombre();
    String descripcion();
    String ejemplo();
    int ejecutar(ContextoComando contexto);
}
