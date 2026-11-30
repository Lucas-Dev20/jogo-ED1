package br.com.gameEd1;

import com.badlogic.gdx.math.Rectangle;

/**
 * Inimigo de teste: patrulha para os dois lados, vira na parede e na beira do buraco
 * (usa a matriz de colisão) e machuca o mago se encostar. Pode trocar o retângulo
 * por um sprite depois.
 */
public class Inimigo {

    private static final float GRAVIDADE = 1000f;
    private static final float VELOCIDADE = 60f;

    private final float largura = 40;
    private final float altura = 56;

    private float x, y;
    private float velocidadeY = 0;
    private int direcao = 1;
    private boolean noChao = false;
    private float tempoAnimacao = 0;  // tempo da animação de andar

    private float empurrao = 0;       // velocidade extra de quem levou golpe
    private float tempoFlash = 0;     // fica branco por um instante ao levar dano
    private int idUltimoGolpe = -1;   // impede que o mesmo golpe acerte duas vezes

    private final Vida vida = new Vida(30, 0f);
    private final int danoDeContato = 10;
    private final Rectangle caixa = new Rectangle();

    public Inimigo(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void atualizar(float delta, MapaColisao colisao) {

        if (tempoFlash > 0) tempoFlash -= delta;
        tempoAnimacao += delta;

        // ---------- horizontal ----------
        float dx = (direcao * VELOCIDADE + empurrao) * delta;
        x += dx;
        empurrao *= Math.max(0f, 1f - 8f * delta);

        if (colisao.colide(x, y, largura, altura)) {
            x -= dx;
            direcao = -direcao;
            empurrao = 0;
        } else if (noChao) {
            // olha o chão logo à frente: se não tem, vira
            float frenteX = direcao > 0 ? x + largura + 2 : x - 3;
            if (!colisao.colide(frenteX, y - 4, 1, 3)) {
                direcao = -direcao;
            }
        }

        // ---------- vertical ----------
        float dt = Math.min(delta, 1f / 30f);
        velocidadeY = Math.max(velocidadeY - GRAVIDADE * dt, -700f);
        y += velocidadeY * dt;
        noChao = false;

        if (colisao.colide(x, y, largura, altura)) {

            float tile = colisao.getTamTile();

            if (velocidadeY <= 0) {
                y = ((int) Math.floor(y / tile) + 1) * tile;
                noChao = true;
            } else {
                y = (int) Math.floor((y + altura) / tile) * tile - altura;
            }
            velocidadeY = 0;
        }
    }

    /** Aplica o dano uma única vez por golpe. Devolve true se acertou. */
    public boolean receberDano(int dano, float empurraoX, int idGolpe) {

        if (vida.estaMorto() || idGolpe == idUltimoGolpe) {
            return false;
        }
        idUltimoGolpe = idGolpe;
        vida.receberDano(dano);
        empurrao = empurraoX;
        tempoFlash = 0.12f;
        return true;
    }

    public Rectangle getCaixa() {
        caixa.set(x, y, largura, altura);
        return caixa;
    }

    public Vida getVida()          { return vida; }
    public boolean estaVivo()      { return !vida.estaMorto(); }
    public boolean estaPiscando()  { return tempoFlash > 0; }
    public int getDanoDeContato()  { return danoDeContato; }
    public float getX()            { return x; }
    public float getY()            { return y; }
    public float getLargura()      { return largura; }
    public float getAltura()       { return altura; }
    public int getDirecao()           { return direcao; }
    public float getTempoAnimacao()   { return tempoAnimacao; }
}
