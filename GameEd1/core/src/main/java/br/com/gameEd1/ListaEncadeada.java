package br.com.gameEd1;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplesmente encadeada genérica.
 * Usada para inimigos, projéteis e armas. O iterador aceita remove(),
 * então dá para tirar elementos enquanto percorre (ex.: flecha que bateu).
 */
public class ListaEncadeada<T> implements Iterable<T> {

    private class No {
        T valor;
        No proximo;
        No(T valor) { this.valor = valor; }
    }

    private No inicio;
    private No fim;
    private int tamanho = 0;

    /** coloca no final da lista */
    public void adicionar(T item) {
        if (item == null) {
            throw new IllegalArgumentException("item não pode ser null");
        }
        No novo = new No(item);
        if (inicio == null) {
            inicio = novo;
            fim = novo;
        } else {
            fim.proximo = novo;
            fim = novo;
        }
        tamanho++;
    }

    /** posição 0 = primeiro. Fora do intervalo devolve null. */
    public T obter(int posicao) {
        if (posicao < 0 || posicao >= tamanho) {
            return null;
        }
        No atual = inicio;
        for (int i = 0; i < posicao; i++) {
            atual = atual.proximo;
        }
        return atual.valor;
    }

    public void limpar() {
        inicio = null;
        fim = null;
        tamanho = 0;
    }

    public int tamanho()        { return tamanho; }
    public boolean estaVazia()  { return tamanho == 0; }

    @Override
    public Iterator<T> iterator() {

        return new Iterator<T>() {

            private No anterior = null;   // nó antes do "atual"
            private No atual = null;      // último devolvido por next()
            private No proximo = inicio;
            private boolean removido = false;

            @Override
            public boolean hasNext() {
                return proximo != null;
            }

            @Override
            public T next() {
                if (proximo == null) {
                    throw new NoSuchElementException();
                }
                if (atual != null && !removido) {
                    anterior = atual;
                }
                atual = proximo;
                proximo = proximo.proximo;
                removido = false;
                return atual.valor;
            }

            @Override
            public void remove() {
                if (atual == null || removido) {
                    throw new IllegalStateException();
                }
                if (anterior == null) {
                    inicio = proximo;
                } else {
                    anterior.proximo = proximo;
                }
                if (atual == fim) {
                    fim = anterior;
                }
                tamanho--;
                removido = true;
            }
        };
    }
}
