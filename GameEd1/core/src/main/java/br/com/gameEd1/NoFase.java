package br.com.gameEd1;

/** Um nó da lista duplamente encadeada: representa um local do mapa. */
public class NoFase {

    final int id;
    final String nome;

    // Onde ficam os PÉS do mago, em pixels da imagem do mapa
    // (x da esquerda para a direita, y de CIMA para baixo, como no Paint)
    final float x;
    final float y;

    // Pontos da trilha entre este nó e o próximo: {x1, y1, x2, y2, ...}
    final float[] trilha;

    NoFase proximo;
    NoFase anterior;

    public NoFase(int id, String nome, float x, float y, float[] trilha) {
        this.id = id;
        this.nome = nome;
        this.x = x;
        this.y = y;
        this.trilha = trilha;
    }
}
