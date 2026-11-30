package br.com.gameEd1;

/** Vetor que implementa Pilha de tamanho fixo (LIFO) que guarda qualquer tipo de item (Generic) */
public class Inventario<T> {

    private final Object[] itens;
    private int tamanho = 0;   // quantos itens há

    // construtor
    public Inventario(int capacidade) {
        if (capacidade <= 0) {
            throw new IllegalArgumentException("capacidade deve ser maior que 0");
        }
        this.itens = new Object[capacidade];
    }

    /** bota o item no topo e dervolve false (e não guarda nada) se estiver cheia */
    public boolean empilhar(T item) {
        if (item == null) {
            throw new IllegalArgumentException("item não pode ser null");
        }
        if (estaCheio()) {
            return false;
        }
        itens[tamanho++] = item;
        return true;
    }

    /** tira e devolve o topo. E devolve null se vazio */
    @SuppressWarnings("unchecked")
    public T desempilhar() {
        if (estaVazio()) {
            return null;
        }
        T topo = (T) itens[--tamanho];
        itens[tamanho] = null;   // não deixa referência velha na pilha
        return topo;
    }

    /** devolve o topo sem tirar. Devolve null se estiver vazia */
    @SuppressWarnings("unchecked")
    public T topo() {
        return estaVazio() ? null : (T) itens[tamanho - 1];
    }

    /** posição 0 = base, tamanho() - 1 = topo. Fora disso devolve null. */
    @SuppressWarnings("unchecked")
    public T obter(int posicao) {
        if (posicao < 0 || posicao >= tamanho) {
            return null;
        }
        return (T) itens[posicao];
    }

    /** Remove todos os itens. */
    public void esvaziar() {
        for (int i = 0; i < tamanho; i++) {
            itens[i] = null;
        }
        tamanho = 0;
    }

    public int tamanho()        { return tamanho; }
    public int capacidade()     { return itens.length; }
    public boolean estaVazio()  { return tamanho == 0; }
    public boolean estaCheio()  { return tamanho == itens.length; }
}
