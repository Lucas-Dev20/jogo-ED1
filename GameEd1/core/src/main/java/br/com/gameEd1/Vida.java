package br.com.gameEd1;

/** Pontos de vida com tempo de invencibilidade depois de levar dano (usada pelo mago e pelos inimigos). */
public class Vida {

    private final int maxima;
    private int atual;

    private final float duracaoInvencivel;   // 0 = nunca fica invencível
    private float tempoInvencivel = 0;

    public Vida(int maxima, float duracaoInvencivel) {
        if (maxima <= 0) {
            throw new IllegalArgumentException("vida máxima deve ser maior que 0");
        }
        this.maxima = maxima;
        this.atual = maxima;
        this.duracaoInvencivel = duracaoInvencivel;
    }

    /** chamar uma vez por quadro */
    public void atualizar(float delta) {
        if (tempoInvencivel > 0) {
            tempoInvencivel -= delta;
        }
    }

    /** Tira vida. Devolve true se o dano foi aplicado (false se morto, invencível ou dano <= 0). */
    public boolean receberDano(int dano) {
        if (dano <= 0 || estaMorto() || estaInvencivel()) {
            return false;
        }
        atual = Math.max(0, atual - dano);
        tempoInvencivel = duracaoInvencivel;
        return true;
    }

    public void curar(int quantidade) {
        if (quantidade > 0 && !estaMorto()) {
            atual = Math.min(maxima, atual + quantidade);
        }
    }

    /** morte instantânea (queda no buraco, por exemplo) */
    public void matar() {
        atual = 0;
    }

    /** vida cheia e sem invencibilidade (usar ao renascer) */
    public void restaurar() {
        atual = maxima;
        tempoInvencivel = 0;
    }

    public int getAtual()                 { return atual; }
    public int getMaxima()                { return maxima; }
    public float getFracao()              { return (float) atual / maxima; }
    public boolean estaMorto()            { return atual <= 0; }
    public boolean estaInvencivel()       { return tempoInvencivel > 0; }
    public float getTempoInvencivel()     { return tempoInvencivel; }
}
