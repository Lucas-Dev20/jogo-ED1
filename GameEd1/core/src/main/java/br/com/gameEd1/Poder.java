package br.com.gameEd1;

/** Um poder que o mago pode carregar no inventário. */
public class Poder {

    public enum Tipo {
        TELEPORTE("Teletransporte", 2),
        FOGO("Bola de Fogo", 5),
        ESCUDO("Escudo", 3),
        ELETRICO("Poder Elétrico", 3),
        VENTO("Vento", 4);

        private final String nome;
        private final int cargasPadrao;

        Tipo(String nome, int cargasPadrao) {
            this.nome = nome;
            this.cargasPadrao = cargasPadrao;
        }

        public String getNome()       { return nome; }
        public int getCargasPadrao()  { return cargasPadrao; }
    }

    private final Tipo tipo;
    private int cargas;

    public Poder(Tipo tipo, int cargas) {
        if (tipo == null) throw new IllegalArgumentException("tipo não pode ser null");
        if (cargas <= 0) throw new IllegalArgumentException("cargas deve ser maior que 0");
        this.tipo = tipo;
        this.cargas = cargas;
    }

    public Tipo getTipo()          { return tipo; }
    public int getCargas()         { return cargas; }
    public boolean estaEsgotado()  { return cargas == 0; }

    public void gastarCarga() {
        if (cargas > 0) cargas--;
    }
}
