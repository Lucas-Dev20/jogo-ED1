package br.com.gameEd1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class InimigoSprites {

    // Tamanho da imagem em que as coordenadas abaixo foram medidas
    private static final float REF_LARGURA = 1376f;
    private static final float REF_ALTURA = 768f;

    // Quantos pixels da tela vale 1 pixel da referência
    // (a altura de uma linha é ~114, então 0,5 deixa o desenho com ~57 px,
    // parecido com a altura da hitbox do Inimigo, que é 56)
    private static final float ESCALA_DESENHO = 0.5f;

    // Linhas: {yTopo, yBase}, inclusive
    private static final int[] Y_MOVENDO   = {59, 172};
    private static final int[] Y_ATACANDO  = {246, 361};
    private static final int[] Y_PULANDO   = {421, 556};   // começa abaixo do texto "PULANDO"
    private static final int[] Y_ESCAPANDO = {636, 748};

    // Frames de cada linha: {xInicio, xFim}, inclusive
    private static final int[][] X_MOVENDO = {
        {34, 115}, {149, 229}, {255, 338}, {364, 458},
        {475, 559}, {584, 682}, {696, 782}, {810, 905}
    };

    private static final int[][] X_ATACANDO = {
        {33, 129}, {142, 223}, {247, 349}, {366, 458}, {475, 594}, {595, 707},
        {712, 791}, {813, 908}, {923, 1026}, {1037, 1140}, {1158, 1253}
    };

    private static final int[][] X_PULANDO = {
        {35, 108}, {149, 221}, {257, 343}, {366, 462},
        {484, 579}, {599, 679}, {713, 793}, {830, 911}
    };

    private static final int[][] X_ESCAPANDO = {
        {37, 143}, {154, 247}, {263, 369}, {389, 475},
        {504, 584}, {614, 694}, {728, 807}
    };

    private final Texture folha;
    private final float escalaTela;   // pixels da tela por pixel real da textura

    private final Animation<TextureRegion> movendo;
    private final Animation<TextureRegion> atacando;
    private final Animation<TextureRegion> pulando;
    private final Animation<TextureRegion> escapando;

    public InimigoSprites() {

        Pixmap original = new Pixmap(Gdx.files.internal("sprites/inimigo.jpeg"));
        Pixmap pixmap = new Pixmap(original.getWidth(), original.getHeight(), Pixmap.Format.RGBA8888);
        pixmap.drawPixmap(original, 0, 0);
        original.dispose();

        pixmap.setBlending(Pixmap.Blending.None);

        // Fundo claro = transparente (mesmo método usado no mago)
        Fase.removerFundoBranco(pixmap);

        folha = new Texture(pixmap);
        folha.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        float sx = pixmap.getWidth() / REF_LARGURA;
        float sy = pixmap.getHeight() / REF_ALTURA;

        pixmap.dispose();

        movendo = new Animation<>(0.1f, fatiar(X_MOVENDO, Y_MOVENDO, sx, sy));
        movendo.setPlayMode(Animation.PlayMode.LOOP);

        atacando = new Animation<>(0.07f, fatiar(X_ATACANDO, Y_ATACANDO, sx, sy));
        atacando.setPlayMode(Animation.PlayMode.NORMAL);

        pulando = new Animation<>(0.1f, fatiar(X_PULANDO, Y_PULANDO, sx, sy));
        pulando.setPlayMode(Animation.PlayMode.NORMAL);

        escapando = new Animation<>(0.1f, fatiar(X_ESCAPANDO, Y_ESCAPANDO, sx, sy));
        escapando.setPlayMode(Animation.PlayMode.NORMAL);

        escalaTela = ESCALA_DESENHO / sx;
    }

    // Corta uma linha. Todos os quadros da linha usam o mesmo Y (topo e base),
    // então os pés ficam sempre na base da região e o pulo "sobe" de verdade.
    private TextureRegion[] fatiar(int[][] xs, int[] ys, float sx, float sy) {

        int y0 = Math.round(ys[0] * sy);
        int y1 = Math.round((ys[1] + 1) * sy);

        TextureRegion[] quadros = new TextureRegion[xs.length];

        for (int i = 0; i < xs.length; i++) {
            int x0 = Math.round(xs[i][0] * sx);
            int x1 = Math.round((xs[i][1] + 1) * sx);
            quadros[i] = new TextureRegion(folha, x0, y0, x1 - x0, y1 - y0);
        }

        return quadros;
    }

    public Animation<TextureRegion> getMovendo()   { return movendo; }
    public Animation<TextureRegion> getAtacando()  { return atacando; }
    public Animation<TextureRegion> getPulando()   { return pulando; }
    public Animation<TextureRegion> getEscapando() { return escapando; }

    /** Multiplique a largura/altura de um quadro por isso para desenhar na tela */
    public float getEscalaTela() { return escalaTela; }

    public void dispose() {
        folha.dispose();
    }
}
