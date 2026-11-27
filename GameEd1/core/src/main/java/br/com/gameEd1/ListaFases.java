package br.com.gameEd1;

/** Lista duplamente encadeada feita à mão. */
public class ListaFases {

    private NoFase primeiro;
    private NoFase ultimo;
    private NoFase atual;     // onde o jogador está
    private int tamanho;

    /** Insere no final da lista. */
    public void adicionar(String nome, float x, float y, float[] trilha) {
        NoFase novo = new NoFase(tamanho + 1, nome, x, y, trilha);

        if (primeiro == null) {          // lista vazia
            primeiro = novo;
            ultimo = novo;
            atual = novo;
        } else {
            ultimo.proximo = novo;       // o antigo último aponta para o novo
            novo.anterior = ultimo;      // o novo aponta de volta
            ultimo = novo;
        }
        tamanho++;
    }

    /** Vai para a próxima fase. Devolve false se já está no final. */
    public boolean avancar() {
        if (atual == null || atual.proximo == null) return false;
        atual = atual.proximo;
        return true;
    }

    /** Volta para a fase anterior. Devolve false se já está no início. */
    public boolean voltar() {
        if (atual == null || atual.anterior == null) return false;
        atual = atual.anterior;
        return true;
    }

    public NoFase getAtual()    { return atual; }
    public NoFase getPrimeiro() { return primeiro; }
    public NoFase getUltimo()   { return ultimo; }

    public boolean estaNoInicio() { return atual == primeiro; }
    public boolean estaNoFinal()  { return atual == ultimo; }
}
