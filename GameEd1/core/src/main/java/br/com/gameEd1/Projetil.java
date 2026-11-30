package br.com.gameEd1;

import com.badlogic.gdx.math.Rectangle;

/** Flecha disparada pelo arco. */
public class Projetil {

    private static final float LARGURA = 42;
    private static final float ALTURA = 9;
    private static final float VIDA_UTIL = 1.2f;   // segundos

    private float x, y;           // canto inferior esquerdo
    private final float velocidadeX;
    private final int dano;
    private final float empurrao;
    private float tempoVivo = 0;
    private final Rectangle caixa = new Rectangle();

    /** (centroX, centroY) é onde a flecha nasce; direcao = +1 direita, -1 esquerda */
    public Projetil(float centroX, float centroY, int direcao, float velocidade, int dano, float empurrao) {
        this.x = centroX - LARGURA / 2;
        this.y = centroY - ALTURA / 2;
        this.velocidadeX = velocidade * direcao;
        this.dano = dano;
        this.empurrao = empurrao;
    }

    /** Anda e devolve false quando a flecha deve sumir (bateu na parede ou acabou o tempo). */
    public boolean atualizar(float delta, MapaColisao colisao) {

        tempoVivo += delta;
        x += velocidadeX * delta;

        return tempoVivo < VIDA_UTIL && !colisao.colide(x, y, LARGURA, ALTURA);
    }

    public Rectangle getCaixa() {
        caixa.set(x, y, LARGURA, ALTURA);
        return caixa;
    }

    public boolean indoParaDireita()  { return velocidadeX > 0; }
    public float getX()               { return x; }
    public float getY()               { return y; }
    public float getLargura()         { return LARGURA; }
    public float getAltura()          { return ALTURA; }
    public int getDano()              { return dano; }
    public float getEmpurrao()        { return empurrao; }
}
