package br.com.gameEd1;

/** Um poder que o mago pode carregar no inventário. */
public class Poder {

    public enum Tipo { TELEPORTE }   // o FOGO entra na etapa do fogo

    private final Tipo tipo;
    private int cargas;

    public Poder(Tipo tipo, int cargas) {
        if (tipo == null) {
            throw new IllegalArgumentException("tipo não pode ser null");
        }
        if (cargas <= 0) {
            throw new IllegalArgumentException("cargas deve ser maior que 0");
        }
        this.tipo = tipo;
        this.cargas = cargas;
    }

    public Tipo getTipo()          { return tipo; }
    public int getCargas()         { return cargas; }
    public boolean estaEsgotado()  { return cargas == 0; }

    /** gasta uma carga */
    public void gastarCarga() {
        if (cargas > 0) {
            cargas--;
        }
    }
}
