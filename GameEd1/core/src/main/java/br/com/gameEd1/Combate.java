package br.com.gameEd1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import java.util.Iterator;

/**
 * Vida do mago + armas + ataques + inimigos + projéteis.
 * A Fase só chama: atualizar(), quadroDoMago(), desenharMundo(), desenharHud() e dispose().
 *
 * Controles:  Z = atacar   |   Q = trocar de arma (sem arma -> arco -> espada -> lança -> machado)
 */
public class Combate {

    // Folha mago_armas.png: 11 colunas x 4 linhas, cada célula 208 x 148.
    // Colunas 0-4 = equipado | colunas 5 em diante = atacando. Linhas: arco, espada, lança, machado.
    private static final int COLUNAS = 11;
    private static final int CELULA_LARGURA = 208;
    private static final int CELULA_ALTURA = 148;
    private static final int QUADROS_EQUIPADO = 5;

    private static final int VIDA_MAXIMA_MAGO = 100;
    private static final float TEMPO_INVENCIVEL = 1.0f;
    private static final float VELOCIDADE_FLECHA = 520f;

    private final MapaColisao colisao;
    private final Texture texPixel;
    private final float escalaTela;          // mesma escala usada para desenhar o mago

    private final Texture folha;
    private final Texture texFlecha;
    private final TextureRegion[][] quadros = new TextureRegion[4][COLUNAS];
    private final TextureRegion regiaoFlecha;
    private final BitmapFont fonte = new BitmapFont();
    private final InimigoSprites spritesInimigo;

    // ---------- estado do mago ----------
    private final Vida vidaMago = new Vida(VIDA_MAXIMA_MAGO, TEMPO_INVENCIVEL);
    private float empurraoMago = 0;
    private boolean olhandoDireita = true;
    private float tempoAndar = 0;

    // ---------- armas ----------
    private final ListaEncadeada<Arma> armas = new ListaEncadeada<>();
    private int indiceArma = -1;             // -1 = sem arma

    // ---------- ataque ----------
    private boolean atacando = false;
    private float tempoAtaque = 0;
    private float recarga = 0;
    private int idGolpe = 0;
    private boolean flechaDisparada = false;

    // ---------- mundo ----------
    private final ListaEncadeada<Inimigo> inimigos = new ListaEncadeada<>();
    private final ListaEncadeada<Projetil> projeteis = new ListaEncadeada<>();

    private final Rectangle caixaGolpe = new Rectangle();
    private final Rectangle caixaMago = new Rectangle();

    public Combate(MapaColisao colisao, Texture texPixel, float escalaTela) {

        this.colisao = colisao;
        this.texPixel = texPixel;
        this.escalaTela = escalaTela;

        folha = new Texture("sprites/mago_armas.png");
        folha.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        for (int linha = 0; linha < 4; linha++) {
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                quadros[linha][coluna] = new TextureRegion(
                    folha, coluna * CELULA_LARGURA, linha * CELULA_ALTURA,
                    CELULA_LARGURA, CELULA_ALTURA);
            }
        }

        texFlecha = new Texture("sprites/flecha.png");
        regiaoFlecha = new TextureRegion(texFlecha);
        spritesInimigo = new InimigoSprites();

        fonte.getData().setScale(1.3f);

        // TEMPORÁRIO: começa com todas as armas (depois elas podem sair de baús)
        armas.adicionar(Arma.ARCO);
        armas.adicionar(Arma.ESPADA);
        armas.adicionar(Arma.LANCA);
        armas.adicionar(Arma.MACHADO);
    }

    public void adicionarInimigo(float x, float y) {
        inimigos.adicionar(new Inimigo(x, y));
    }

    /** Desbloqueia uma arma (ex.: ao abrir um baú). Não repete arma que já tem. */
    public void desbloquearArma(Arma arma) {
        for (Arma a : armas) {
            if (a == arma) return;
        }
        armas.adicionar(arma);
    }

    // =====================================================================
    //  ATUALIZAÇÃO (uma vez por quadro, com o jogo rodando)
    // =====================================================================

    public void atualizar(float delta, float magoX, float magoY, boolean direita,
                          float hitLargura, float hitAltura, boolean movendo) {

        olhandoDireita = direita;
        vidaMago.atualizar(delta);
        caixaMago.set(magoX, magoY, hitLargura, hitAltura);

        if (movendo && !atacando) tempoAndar += delta;
        if (!movendo) tempoAndar = 0;

        // trocar de arma
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q) && !atacando) {
            trocarArma();
        }

        // começar ataque
        if (recarga > 0) recarga -= delta;

        Arma arma = armaAtual();

        if (arma != null && !atacando && recarga <= 0 && Gdx.input.isKeyJustPressed(Input.Keys.Z)) {
            atacando = true;
            tempoAtaque = 0;
            idGolpe++;
            flechaDisparada = false;
        }

        // andamento do ataque
        if (atacando && arma != null) {
            tempoAtaque += delta;
            aplicarGolpe(arma);

            if (tempoAtaque >= arma.duracaoAtaque()) {
                atacando = false;
                recarga = arma.getRecarga();
            }
        }

        atualizarProjeteis(delta);
        atualizarInimigos(delta);
    }

    private void trocarArma() {
        indiceArma++;
        if (indiceArma >= armas.tamanho()) {
            indiceArma = -1;   // volta para "sem arma"
        }
    }

    private Arma armaAtual() {
        return indiceArma < 0 ? null : armas.obter(indiceArma);
    }

    private int quadroDeAtaque(Arma arma) {
        int q = (int) (tempoAtaque / arma.getTempoPorQuadro());
        return Math.min(q, arma.getQuadrosAtaque() - 1);
    }

    // Acerta os inimigos (corpo a corpo) ou solta a flecha (arco)
    private void aplicarGolpe(Arma arma) {

        int quadro = quadroDeAtaque(arma);
        int sentido = olhandoDireita ? 1 : -1;

        if (arma.isADistancia()) {

            if (!flechaDisparada && quadro >= arma.getQuadroInicioGolpe()) {
                flechaDisparada = true;

                float centroX = caixaMago.x + caixaMago.width / 2 + sentido * (caixaMago.width / 2 + 24);
                float centroY = caixaMago.y + 44;

                projeteis.adicionar(new Projetil(centroX, centroY, sentido,
                    VELOCIDADE_FLECHA, arma.getDano(), 220f));
            }
            return;
        }

        if (quadro < arma.getQuadroInicioGolpe() || quadro > arma.getQuadroFimGolpe()) {
            return;   // ainda preparando ou já terminando: não machuca
        }

        float x = olhandoDireita ? caixaMago.x + caixaMago.width : caixaMago.x - arma.getLargura();
        caixaGolpe.set(x, caixaMago.y + arma.getYBase(), arma.getLargura(), arma.getAltura());

        for (Inimigo inimigo : inimigos) {
            if (inimigo.estaVivo() && caixaGolpe.overlaps(inimigo.getCaixa())) {
                inimigo.receberDano(arma.getDano(), sentido * arma.getEmpurrao(), idGolpe);
            }
        }
    }

    private void atualizarProjeteis(float delta) {

        Iterator<Projetil> it = projeteis.iterator();

        while (it.hasNext()) {

            Projetil flecha = it.next();
            boolean continua = flecha.atualizar(delta, colisao);

            if (continua) {
                for (Inimigo inimigo : inimigos) {
                    if (inimigo.estaVivo() && flecha.getCaixa().overlaps(inimigo.getCaixa())) {
                        float sentido = flecha.indoParaDireita() ? 1 : -1;
                        inimigo.receberDano(flecha.getDano(), sentido * flecha.getEmpurrao(), ++idGolpe);
                        continua = false;   // a flecha some ao acertar
                        break;
                    }
                }
            }

            if (!continua) {
                it.remove();
            }
        }
    }

    private void atualizarInimigos(float delta) {

        Iterator<Inimigo> it = inimigos.iterator();

        while (it.hasNext()) {

            Inimigo inimigo = it.next();

            if (!inimigo.estaVivo()) {
                it.remove();
                continue;
            }

            inimigo.atualizar(delta, colisao);

            // encostou no mago: dano + empurrão
            if (inimigo.getCaixa().overlaps(caixaMago) && vidaMago.receberDano(inimigo.getDanoDeContato())) {
                float centroMago = caixaMago.x + caixaMago.width / 2;
                float centroInimigo = inimigo.getX() + inimigo.getLargura() / 2;
                empurraoMago = centroMago < centroInimigo ? -320f : 320f;
            }
        }
    }

    /** Deslocamento horizontal (em pixels) que o mago deve sofrer neste quadro por ter levado dano. */
    public float pegarEmpurrao(float delta) {
        float dx = empurraoMago * delta;
        empurraoMago *= Math.max(0f, 1f - 6f * delta);
        return dx;
    }

    // =====================================================================
    //  CONSULTAS PARA A FASE
    // =====================================================================

    public boolean estaAtacando()         { return atacando; }
    public boolean temArma()              { return armaAtual() != null; }
    public Vida getVida()                 { return vidaMago; }

    /** pisca enquanto está invencível */
    public boolean deveDesenharMago() {
        return !vidaMago.estaInvencivel() || ((int) (vidaMago.getTempoInvencivel() * 12) % 2 == 0);
    }

    /** Depois que o mago morre: vida cheia e sem ataque em andamento. */
    public void renascer() {
        vidaMago.restaurar();
        atacando = false;
        recarga = 0;
        empurraoMago = 0;
    }

    /** Quadro do mago com arma. Devolve null se estiver sem arma (a Fase usa as animações normais). */
    public TextureRegion quadroDoMago(boolean movendo, boolean noChao) {

        Arma arma = armaAtual();
        if (arma == null) return null;

        int linha = arma.getLinha();

        if (atacando) {
            return quadros[linha][QUADROS_EQUIPADO + quadroDeAtaque(arma)];
        }

        int coluna;
        if (!noChao)      coluna = 3;                                          // no ar
        else if (movendo) coluna = (int) (tempoAndar / 0.1f) % QUADROS_EQUIPADO; // andando
        else              coluna = 0;                                          // parado

        return quadros[linha][coluna];
    }

    // =====================================================================
    //  DESENHO
    // =====================================================================

    /** Inimigos e flechas (chamar dentro do batch, antes de desenhar o mago). */
    public void desenharMundo(SpriteBatch batch) {

        for (Inimigo inimigo : inimigos) {

            float x = inimigo.getX(), y = inimigo.getY();
            float l = inimigo.getLargura(), a = inimigo.getAltura();

            // quadro de andar, com os pés na base da hitbox e centrado nela
            TextureRegion quadro = spritesInimigo.getMovendo().getKeyFrame(inimigo.getTempoAnimacao());
            float largura = quadro.getRegionWidth() * spritesInimigo.getEscalaTela();
            float altura = quadro.getRegionHeight() * spritesInimigo.getEscalaTela();
            float centroX = x + l / 2;

            // fica avermelhado por um instante ao levar dano
            if (inimigo.estaPiscando()) batch.setColor(1f, 0.35f, 0.35f, 1f);
            else                        batch.setColor(Color.WHITE);

            if (inimigo.getDirecao() > 0) {
                batch.draw(quadro, centroX - largura / 2, y, largura, altura);
            } else {
                // largura negativa = espelhado
                batch.draw(quadro, centroX + largura / 2, y, -largura, altura);
            }

            // barrinha de vida
            batch.setColor(0f, 0f, 0f, 0.8f);
            batch.draw(texPixel, x, y + a + 6, l, 5);
            batch.setColor(0.2f, 0.9f, 0.3f, 1f);
            batch.draw(texPixel, x, y + a + 6, l * inimigo.getVida().getFracao(), 5);
        }
        batch.setColor(Color.WHITE);

        for (Projetil flecha : projeteis) {
            if (flecha.indoParaDireita()) {
                batch.draw(regiaoFlecha, flecha.getX(), flecha.getY(), flecha.getLargura(), flecha.getAltura());
            } else {
                batch.draw(regiaoFlecha, flecha.getX() + flecha.getLargura(), flecha.getY(),
                    -flecha.getLargura(), flecha.getAltura());
            }
        }
    }

    /** Barra de vida e nome da arma. (x, y) = canto inferior esquerdo da barra, em coordenadas do mundo. */
    public void desenharHud(SpriteBatch batch, float x, float y) {

        float largura = 220, altura = 22;

        batch.setColor(0f, 0f, 0f, 0.75f);
        batch.draw(texPixel, x - 3, y - 3, largura + 6, altura + 6);

        float f = vidaMago.getFracao();
        if (f > 0.5f)       batch.setColor(0.2f, 0.8f, 0.3f, 1f);
        else if (f > 0.25f) batch.setColor(0.95f, 0.75f, 0.15f, 1f);
        else                batch.setColor(0.9f, 0.2f, 0.2f, 1f);
        batch.draw(texPixel, x, y, largura * f, altura);
        batch.setColor(Color.WHITE);

        fonte.draw(batch, "VIDA " + vidaMago.getAtual() + "/" + vidaMago.getMaxima(), x + 6, y + altura - 3);

        Arma arma = armaAtual();
        String nome = (arma == null) ? "Sem arma" : arma.getNome() + "  (dano " + arma.getDano() + ")";
        fonte.draw(batch, "[Q] " + nome + "   [Z] atacar", x, y - 10);
    }

    public void dispose() {
        folha.dispose();
        texFlecha.dispose();
        fonte.dispose();
        spritesInimigo.dispose();
    }
}
