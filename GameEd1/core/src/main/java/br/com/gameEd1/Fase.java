package br.com.gameEd1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector2;

import java.io.IOException;

public class Fase extends ScreenAdapter {
    private static final String CAMINHO_MAPA = "mapas/casaMago.tmx";
    private static final float ESCALA_MAPA = 2f;       // 1 tile de 16 px vira 32 px na tela

    private TiledMap mapa;
    private OrthogonalTiledMapRenderer rendererMapa;
    private float mundoLargura, mundoAltura;   // calculados pelo tamanho do mapa

    // Camera
    private static final float VIEW_LARGURA = 1280;   // o que aparece na tela
    private static final float VIEW_ALTURA = 720;

    // Topo da água do mapa
    // Se os pés do mago ficam abaixo disso, ele caiu no buraco.
    private static final float ALTURA_DO_BURACO = 52f;
    private OrthographicCamera camera;
    private Viewport viewport;

    // Estados do teletransporte
    private enum EstadoTeleporte {
        NENHUM,       // jogando normalmente
        SUMINDO,      // animação de desaparecer (esquerda -> direita)
        ESCOLHENDO,   // mago invisível, jogador move a luz
        APARECENDO    // animação de aparecer (direita -> esquerda)
    }

    // 2. VARIÁVEIS

    private SpriteBatch batch;
    private Texture chao;
    private Texture background;

    // ---------- MAGO ----------
    private Texture magoSheet;

    private Animation<TextureRegion> animacaoAndando;    // linha 1 (8 quadros)
    private Animation<TextureRegion> animacaoPoder;      // linha 2 (11 quadros)
    private TextureRegion[] quadrosPulo;                 // linha 3 (8 quadros)
    private Animation<TextureRegion> animacaoSumindo;    // linha 4, da esquerda p/ direita
    private Animation<TextureRegion> animacaoAparecendo; // linha 4, da direita p/ esquerda

    // Tamanho de referência da imagem do mago (a imagem que você mandou no chat).
    // As coordenadas abaixo foram medidas nessa referência e são convertidas
    // automaticamente se o arquivo real tiver outra resolução (mesma proporção).
    private static final float REF_LARGURA = 1410f;
    private static final float REF_ALTURA = 768f;

    // Metade da largura de cada "célula" de quadro, na referência
    private static final float MEIA_CELULA = 56f;

    // Quantos pixels da tela vale 1 pixel da referência (controla o tamanho do mago)
    private static final float ESCALA_DESENHO = 0.7f;

    // Fator tela/pixel real da textura (calculado no show())
    private float escalaTela = 1f;

    // Controle das animações
    private float tempoAnimacao = 0;
    private float tempoPoder = 0;
    private float tempoPouso = 0;
    private boolean lancandoPoder = false;

    // Posição do MAGO (magoX = lado esquerdo da hitbox, magoY = pés)
    private float magoX = 382;   // em frente à casa
    private float magoY = 192;

    // Hitbox do MAGO
    private final float hitLargura = 36;
    private final float hitAltura = 72;

    // Velocidade
    private float velocidade = 200;

    // Controle do pulo
    private float velocidadePulo = 400;

    // Gravidade
    private float gravidade = 1000;

    // Velocidade vertical
    private float velocidadeY = 0;

    // Verificar se o mago está no chão
    private boolean estaNoChao = true;

    // Direção
    private boolean olhandoDireita = true;

    // ---------- TELETRANSPORTE ----------
    private static final int CARGAS_TELEPORTE = 2;
    private static final float VELOCIDADE_LUZ = 300f;

    private EstadoTeleporte estadoTP = EstadoTeleporte.NENHUM;
    private int teletransportes = 0;   // quantas vezes ainda pode teletransportar
    private float tempoTP = 0;

    // Posição da luz que mostra onde o mago vai aparecer (cursorY = pés)
    private float cursorX = 0;
    private float cursorY = 64;

    private Texture texBrilho;   // luz da escolha
    private Texture texBolinha;  // bolinhas roxas (tentativas)

    // ---------- INVENTÁRIO NA TELA ----------
    private static final float SLOT_TAM = 80;
    private static final float SLOT_ESPACO = 12;
    private static final float SLOT_MARGEM = 24;
    private static final Color COR_BORDA = new Color(0.55f, 0.55f, 0.70f, 1f);
    private static final Color COR_BORDA_TOPO = new Color(1f, 0.82f, 0.25f, 1f);
    private static final Color COR_FUNDO_SLOT = new Color(0.08f, 0.08f, 0.16f, 1f);

    private boolean inventarioAberto = false;   // o E abre e fecha
    private float tempoIcones = 0;              // anima os sprites dos slots
    private Texture texPixel;                   // quadradinho branco para desenhar os slots

    // Colisão (matriz 0/1) e combate (vida, armas, inimigos)
    private MapaColisao colisao;
    private Combate combate;


    // ---------- ÍCONE DO TELETRANSPORTE (sai do baú) ----------
    private Texture teleporteSheet;
    private Animation<TextureRegion> animacaoItem;

    private final float itemTam = 64;     // tamanho desenhado
    private final float itemHit = 40;     // área para pegar o ícone
    private boolean itemSurgiu = false;
    private boolean itemColetado = false;
    private float tempoItem = 0;

    // ---------- BAÚ ----------
    private Texture bauSheet;
    private Animation<TextureRegion> animacaoBau;

    // Posição e tamanho do baú
    // bauY = 64 -> baú no chão (abre pulando em cima).
    // Para abrir por baixo, deixe o baú flutuando, ex: bauY = 150.
    private float bauX = 640;
    private float bauY = 192;
    private final float bauLargura = 64;
    private final float bauAltura = 64;

    // Estado do baú
    private boolean bauAbrindo = false;
    private float tempoBau = 0;

    // Nó da lista (vindo do MapaScreen)
    private final Main game;
    private final NoFase no;
    private final Inventario<Poder> inventario;

    public Fase(Main game, NoFase no) {
        this.game = game;
        this.no = no;
        this.inventario = game.getInventario();
    }

    // 3. CREATE
    @Override
    public void show() {

        batch = new SpriteBatch();
        // so pra verificar se ta abrindo a fase do no correto
        Gdx.app.log("FASE", "abrindo: " + no.nome);
        //inicalização da camera e viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_LARGURA, VIEW_ALTURA, camera);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        // Carregar chão
        chao = new Texture("sprites/terra.png");

        // Carregar background
        background = new Texture("ceuAzul.png");

        // carregamento do mapa e suas camadaas
        mapa = new TmxMapLoader().load(CAMINHO_MAPA);
        rendererMapa = new OrthogonalTiledMapRenderer(mapa, ESCALA_MAPA, batch);
        mundoLargura = mapa.getProperties().get("width", Integer.class) * 16 * ESCALA_MAPA;
        mundoAltura = mapa.getProperties().get("height", Integer.class) * 16 * ESCALA_MAPA;

        // matriz de colisão: 0 = livre, 1 = sólido (lida da camada "colisoes" do Tiled)
        colisao = new MapaColisao(mapa, ESCALA_MAPA);

        // ---------- MAGO ----------
        carregarMago();

        // ---------- BAÚ ----------
        bauSheet = carregarSemMagenta("sprites/bau.jpg", false);
        bauSheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        int larguraQuadro = bauSheet.getWidth() / 4;
        int alturaQuadro = bauSheet.getHeight();

        TextureRegion[] quadrosBau = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            quadrosBau[i] = new TextureRegion(bauSheet, i * larguraQuadro, 0, larguraQuadro, alturaQuadro);
        }

        animacaoBau = new Animation<>(0.12f, quadrosBau);
        animacaoBau.setPlayMode(Animation.PlayMode.NORMAL);

        // Se o item do baú já foi coletado (save), o baú começa aberto e vazio
        if (game.isBauCasaMagoColetado()) {
            bauAbrindo = true;
            tempoBau = animacaoBau.getAnimationDuration();   // último quadro: aberto
            itemSurgiu = true;
            itemColetado = true;                             // sem ícone para pegar de novo
        }

        // ---------- ÍCONE DO TELETRANSPORTE ----------
        teleporteSheet = carregarSemMagenta("sprites/teleporte.jpg", true);
        teleporteSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        int larguraIcone = teleporteSheet.getWidth() / 4;
        int alturaIcone = teleporteSheet.getHeight();

        TextureRegion[] quadrosItem = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            quadrosItem[i] = new TextureRegion(teleporteSheet, i * larguraIcone, 0, larguraIcone, alturaIcone);
        }

        animacaoItem = new Animation<>(0.15f, quadrosItem);
        animacaoItem.setPlayMode(Animation.PlayMode.LOOP);

        // ---------- LUZ E BOLINHAS ----------
        texBrilho = criarTexturaBrilho();
        texBolinha = criarTexturaBolinha();

        texPixel = criarTexturaPixel();

        // vida, armas e inimigos de teste (caem no chão sozinhos)
        combate = new Combate(colisao, texPixel, escalaTela);
        // inimigos de teste, espalhados pelos trechos de chão plano (x, altura do chão)
        combate.adicionarInimigo(1200, 192);
        combate.adicionarInimigo(1700, 192);
        combate.adicionarInimigo(2300, 192);
        combate.adicionarInimigo(4200, 192);
        combate.adicionarInimigo(4600, 192);
        combate.adicionarInimigo(5200, 192);
        combate.adicionarInimigo(8050, 288);   // trecho mais alto
        combate.adicionarInimigo(8700, 192);
        combate.adicionarInimigo(9150, 192);
        combate.adicionarInimigo(9500, 128);   // trecho mais baixo
        combate.adicionarInimigo(11150, 192);
        combate.adicionarInimigo(13450, 352);  // perto do fim do mapa

        // esses aqui é só pra iniciarmos com 1 poder
        inventario.empilhar(new Poder(Poder.Tipo.TELEPORTE, 1));   // TEMPORÁRIO

        fontePausa = new BitmapFont();
        fontePausa.getData().setScale(2);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    // 4. RENDER
    @Override
    public void render(float delta) {

        // ESC abre e fecha o menu de pausa
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pausado = !pausado;
            opcaoPausa = 0;
            mensagemPausa = "";
        }

        TextureRegion quadroMago = ultimoQuadroMago;   // pausado: mantém o quadro congelado

        if (!pausado) {

            boolean movendo = false;

            switch (estadoTP) {

                case NENHUM:
                    movendo = atualizarMago(delta);
                    verificarItem();
                    break;

                case SUMINDO:
                    tempoTP += delta;

                    if (animacaoSumindo.isAnimationFinished(tempoTP)) {
                        estadoTP = EstadoTeleporte.ESCOLHENDO;
                        tempoTP = 0;

                        // a luz começa onde o mago estava
                        cursorX = magoX + hitLargura / 2;
                        cursorY = magoY;
                    }
                    break;

                case ESCOLHENDO:
                    atualizarEscolha(delta);
                    break;

                case APARECENDO:
                    tempoTP += delta;

                    if (animacaoAparecendo.isAnimationFinished(tempoTP)) {
                        estadoTP = EstadoTeleporte.NENHUM;
                    }
                    break;
            }

            // Atualizar animação do baú
            if (bauAbrindo) {
                tempoBau += delta;
            }

            // Quando o baú termina de abrir, o ícone surge
            if (bauAbrindo && !itemSurgiu && animacaoBau.isAnimationFinished(tempoBau)) {
                itemSurgiu = true;
                tempoItem = 0;
            }
            if (itemSurgiu && !itemColetado) {
                tempoItem += delta;
            }

            quadroMago = escolherQuadroMago(movendo);
            ultimoQuadroMago = quadroMago;

        } else {
            atualizarMenuPausa();
        }

        TextureRegion quadroBau = animacaoBau.getKeyFrame(tempoBau);

        // o "E" abre e fecha o inventário
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            inventarioAberto = !inventarioAberto;
        }
        tempoIcones += delta;

        // mais coisas sobre a camera
        atualizarCamera();

        ScreenUtils.clear(0, 0, 0, 1);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        rendererMapa.setView(camera);

        // desenha todas as camadas do mapa e as animações
        // (render() abre e fecha o batch sozinho, por isso vem antes do begin)
        rendererMapa.render();

        batch.begin();

        float esquerda = camera.position.x - VIEW_LARGURA / 2;
        float baixo = camera.position.y - VIEW_ALTURA / 2;

        // Desenhar o baú
        batch.draw(quadroBau, bauX, bauY, bauLargura, bauAltura);

        // Desenhar o ícone flutuando
        if (itemSurgiu && !itemColetado) {
            batch.draw(animacaoItem.getKeyFrame(tempoItem), itemX(), itemY(), itemTam, itemTam);
        }

        // Desenhar inimigos e flechas
        combate.desenharMundo(batch);

        // Desenhar o MAGO (null = invisível, enquanto escolhe onde aparecer)
        if (quadroMago != null && combate.deveDesenharMago()) {
            desenharMago(quadroMago);
        }

        // Desenhar a luz da escolha do teletransporte
        if (estadoTP == EstadoTeleporte.ESCOLHENDO) {
            desenharLuz();
        }

        // Desenhar as bolinhas roxas (tentativas restantes)
        Poder topoHud = inventario.topo();
        int cargasHud = (topoHud != null) ? topoHud.getCargas() : 0;
        for (int i = 0; i < cargasHud; i++) {
            batch.draw(texBolinha,
                esquerda + 20 + i * 28,
                baixo + VIEW_ALTURA - 44,
                22, 22
            );
        }

        // barra de vida e arma atual
        combate.desenharHud(batch, esquerda + 20, baixo + VIEW_ALTURA - 90);

        //desenha o invetario
        if (inventarioAberto) {
            desenharInventario(esquerda);
        }

        if (pausado) {
            desenharMenuPausa(esquerda);
        }

        batch.end();
    }


    // ---------- LÓGICA DO MAGO ----------

    // Entrada, física e colisões. Devolve true se o mago está andando.
    private boolean atualizarMago(float delta) {

        float magoXAnterior = magoX;
        float magoYAnterior = magoY;
        boolean estavaNoChao = estaNoChao;

        boolean movendo = false;

        // TECLA X: usa o poder do TOPO da pilha, ou so a animação se não houver
        if (Gdx.input.isKeyJustPressed(Input.Keys.X) && !lancandoPoder && !combate.estaAtacando()) {

            Poder topo = inventario.topo();

            if (topo != null) {
                switch (topo.getTipo()) {
                    case TELEPORTE:
                        iniciarTeleporte();
                        return false;
                }
            } else if (estaNoChao) {

                lancandoPoder = true;

                tempoPoder = 0;
            }
        }

        // Andar (o mago fica parado enquanto lança o poder)
        if (!lancandoPoder && !combate.estaAtacando()) {

            // Andar para direita
            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {

                magoX += velocidade * delta;

                olhandoDireita = true;

                movendo = true;
            }

            // Andar para esquerda
            else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {

                magoX -= velocidade * delta;

                olhandoDireita = false;

                movendo = true;
            }
        }

        // ---------- EMPURRÃO (quando leva dano de um inimigo) ----------
        magoX += combate.pegarEmpurrao(delta);

        // ---------- COLISÃO HORIZONTAL (matriz) ----------
        if (colisao.colide(magoX, magoY, hitLargura, hitAltura)) {
            magoX = magoXAnterior;   // bateu na parede: desfaz o passo
        }

        // ---------- PULO (ESPAÇO ou seta para cima) ----------
        boolean pediuPulo = Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.UP);

        if (pediuPulo && estaNoChao && !lancandoPoder && !combate.estaAtacando()) {
            velocidadeY = velocidadePulo;
        }

        // ---------- GRAVIDADE + COLISÃO VERTICAL (matriz) ----------
        float dt = Math.min(delta, 1f / 30f);        // evita atravessar o chão se o jogo travar
        velocidadeY -= gravidade * dt;
        velocidadeY = Math.max(velocidadeY, -700f);  // velocidade máxima de queda

        magoY += velocidadeY * dt;
        estaNoChao = false;

        if (colisao.colide(magoX, magoY, hitLargura, hitAltura)) {

            float tile = colisao.getTamTile();

            if (velocidadeY <= 0) {
                // caindo: pousa em cima do tile
                int linhaDeBaixo = (int) Math.floor(magoY / tile);
                magoY = (linhaDeBaixo + 1) * tile;
                estaNoChao = true;
            } else {
                // subindo: bateu a cabeça no teto
                int linhaDeBaixo = (int) Math.floor((magoY + hitAltura) / tile);
                magoY = linhaDeBaixo * tile - hitAltura;
            }
            velocidadeY = 0;
        }

        // não sai do mundo pelos lados
        magoX = Math.max(0, Math.min(mundoLargura - hitLargura, magoX));

        // encostar no baú abre
        if (colideComBau()) {
            abrirBau();
        }

        // Acabou de pousar: toca os quadros de pouso por um instante
        if (estaNoChao && !estavaNoChao) {
            tempoPouso = 0.14f;
        }
        if (tempoPouso > 0) {
            tempoPouso -= delta;
        }

        // ---------- COMBATE: vida, ataques, inimigos, flechas ----------
        combate.atualizar(delta, magoX, magoY, olhandoDireita,
            hitLargura, hitAltura, movendo);

        // caiu no buraco: morte instantânea (não importa quanta vida ainda tinha)
        if (magoY < ALTURA_DO_BURACO) {
            combate.getVida().matar();
        }

        // ficou sem vida (dano ou queda): mostra a tela de GAME OVER
        if (combate.getVida().estaMorto()) {
            game.setScreen(new GameOverScreen(game, no));
            return movendo;
        }

        return movendo;
    }

    // Escolhe o quadro do mago conforme o estado atual (null = não desenhar)
    private TextureRegion escolherQuadroMago(boolean movendo) {

        switch (estadoTP) {

            case SUMINDO:
                return animacaoSumindo.getKeyFrame(tempoTP);

            case ESCOLHENDO:
                return null;

            case APARECENDO:
                return animacaoAparecendo.getKeyFrame(tempoTP);

            default:
                break;
        }

        // com arma equipada (ou atacando) usa os quadros da folha mago_armas.png
        TextureRegion quadroArma = combate.quadroDoMago(movendo, estaNoChao);
        if (quadroArma != null) {
            return quadroArma;
        }

        if (lancandoPoder) {

            tempoPoder += Gdx.graphics.getDeltaTime();

            TextureRegion quadro = animacaoPoder.getKeyFrame(tempoPoder);

            if (animacaoPoder.isAnimationFinished(tempoPoder)) {
                lancandoPoder = false;
            }

            return quadro;
        }

        if (!estaNoChao) {

            // Pulando: o quadro depende da velocidade vertical
            if (velocidadeY > 250) {
                return quadrosPulo[2]; // impulso
            } else if (velocidadeY > 80) {
                return quadrosPulo[3]; // subindo
            } else if (velocidadeY >= -80) {
                return quadrosPulo[4]; // topo do pulo
            } else {
                return quadrosPulo[5]; // caindo
            }
        }

        if (movendo) {

            tempoAnimacao += Gdx.graphics.getDeltaTime();

            return animacaoAndando.getKeyFrame(tempoAnimacao);
        }

        if (tempoPouso > 0) {

            return tempoPouso > 0.07f ? quadrosPulo[6] : quadrosPulo[7];
        }

        return animacaoAndando.getKeyFrames()[0];
    }

    // Desenha o mago centralizado na hitbox, com os pés em magoY
    private void desenharMago(TextureRegion quadro) {

        float largura = quadro.getRegionWidth() * escalaTela;
        float altura = quadro.getRegionHeight() * escalaTela;
        float centroX = magoX + hitLargura / 2;

        if (olhandoDireita) {
            batch.draw(quadro, centroX - largura / 2, magoY, largura, altura);
        } else {
            // largura negativa = espelhado
            batch.draw(quadro, centroX + largura / 2, magoY, -largura, altura);
        }
    }


    // ---------- TELETRANSPORTE ----------

    // Primeiro X: gasta uma tentativa e o mago começa a sumir
    private void iniciarTeleporte() {

        consumirTopo();

        estadoTP = EstadoTeleporte.SUMINDO;

        tempoTP = 0;

        velocidadeY = 0;
    }

    // Mago invisível: setas movem a luz, X confirma
    private void atualizarEscolha(float delta) {

        tempoTP += delta; // usado para a luz pulsar

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) cursorX += VELOCIDADE_LUZ * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT))  cursorX -= VELOCIDADE_LUZ * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.UP))    cursorY += VELOCIDADE_LUZ * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN))  cursorY -= VELOCIDADE_LUZ * delta;

        // a luz nunca passa do chão nem sai da tela
        float metade = hitLargura / 2;
        cursorX = Math.max(metade, Math.min(mundoLargura - metade, cursorX));
        cursorY = Math.max(0, Math.min(mundoAltura - hitAltura, cursorY));

        // Segundo X: o mago aparece onde está a luz
        if (Gdx.input.isKeyJustPressed(Input.Keys.X)) {
            confirmarTeleporte();
        }
    }

    private void confirmarTeleporte() {

        // não deixa aparecer dentro de uma parede
        if (colisao.colide(cursorX - hitLargura / 2, cursorY, hitLargura, hitAltura)) {
            return;
        }

        magoX = cursorX - hitLargura / 2;
        magoY = cursorY;

        velocidadeY = 0;

        estaNoChao = true;

        estadoTP = EstadoTeleporte.APARECENDO;

        tempoTP = 0;
    }

    // Luz com brilho aditivo, pulsando
    private void desenharLuz() {

        float pulso = 1f + 0.15f * (float) Math.sin(tempoTP * 8f);

        float centroX = cursorX;
        float centroY = cursorY + hitAltura / 2;

        float grande = 70 * pulso;
        float nucleo = 26 * pulso;

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);

        batch.draw(texBrilho, centroX - grande / 2, centroY - grande / 2, grande, grande);
        batch.draw(texBrilho, centroX - nucleo / 2, centroY - nucleo / 2, nucleo, nucleo);

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }


    // ---------- ÍCONE DO TELETRANSPORTE ----------

    private float itemX() {
        return bauX + bauLargura / 2 - itemTam / 2;
    }

    // Sobe do baú até ficar flutuando acima dele
    private float itemY() {

        float inicio = bauY + bauAltura * 0.4f;
        float fim = bauY + bauAltura + 20;

        float subida = Math.min(1f, tempoItem / 0.5f);

        float y = inicio + (fim - inicio) * subida;

        if (subida >= 1f) {
            y += (float) Math.sin(tempoItem * 4f) * 6f;
        }

        return y;
    }

    // Mago encostou no ícone: ganha as tentativas
    private void verificarItem() {

        if (!itemSurgiu || itemColetado) return;

        float ix = itemX() + (itemTam - itemHit) / 2;
        float iy = itemY() + (itemTam - itemHit) / 2;

        boolean encostou = magoX < ix + itemHit
            && magoX + hitLargura > ix
            && magoY < iy + itemHit
            && magoY + hitAltura > iy;

        // coleta dos itens do báu
        if (encostou) {
            if (inventario.empilhar(new Poder(Poder.Tipo.TELEPORTE, CARGAS_TELEPORTE))) {
                itemColetado = true;
                game.setBauCasaMagoColetado(true);   // o save passa a lembrar
            }
        }
    }


    // ---------- CARREGAMENTO DE IMAGENS ----------

    // Carrega o sprite sheet do mago, tira o fundo branco e fatia as animações
    private void carregarMago() {

        Pixmap original = new Pixmap(Gdx.files.internal("sprites/mago.jpg"));
        Pixmap pixmap = new Pixmap(original.getWidth(), original.getHeight(), Pixmap.Format.RGBA8888);
        pixmap.drawPixmap(original, 0, 0);
        original.dispose();

        pixmap.setBlending(Pixmap.Blending.None);

        // Fundo branco -> transparente (só o branco ligado às bordas; a barba do mago fica)
        removerFundoBranco(pixmap);

        float sx = pixmap.getWidth() / REF_LARGURA;
        float sy = pixmap.getHeight() / REF_ALTURA;

        // Apaga o texto "PULANDO", que encosta na área do pulo
        pixmap.setColor(0, 0, 0, 0);
        pixmap.fillRectangle(
            Math.round(15 * sx), Math.round(392 * sy),
            Math.round(125 * sx), Math.round(38 * sy)
        );

        magoSheet = new Texture(pixmap);
        magoSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        // Linha 1: andando (8 quadros)
        TextureRegion[] andando = fatiarLinha(magoSheet, pixmap, 75f, 113.3f, 8, 50f, 170f, sx, sy, true);

        // Linha 2: lançando poder (11 quadros)
        TextureRegion[] poder = fatiarLinha(magoSheet, pixmap, 75f, 113.7f, 11, 234f, 352f, sx, sy, true);

        // Linha 3: pulando (8 quadros)
        quadrosPulo = fatiarLinha(magoSheet, pixmap, 72f, 113.7f, 8, 388f, 555f, sx, sy, true);

        // Linha 4: desaparecendo (8 quadros). Todos os quadros usam a mesma altura,
        // senão as partículas "cairiam" até o chão.
        TextureRegion[] sumindo = fatiarLinha(magoSheet, pixmap, 75f, 113.7f, 8, 622f, 748f, sx, sy, false);

        pixmap.dispose();

        animacaoAndando = new Animation<>(0.1f, andando);
        animacaoAndando.setPlayMode(Animation.PlayMode.LOOP);

        animacaoPoder = new Animation<>(0.07f, poder);
        animacaoPoder.setPlayMode(Animation.PlayMode.NORMAL);

        // Sumir: esquerda -> direita
        animacaoSumindo = new Animation<>(0.08f, sumindo);
        animacaoSumindo.setPlayMode(Animation.PlayMode.NORMAL);

        // Aparecer: os mesmos quadros, da direita -> esquerda
        animacaoAparecendo = new Animation<>(0.08f, sumindo);
        animacaoAparecendo.setPlayMode(Animation.PlayMode.REVERSED);

        // pixels da tela por pixel real da textura
        escalaTela = ESCALA_DESENHO / sx;
    }

    // Corta uma linha do sprite sheet. Cada quadro tem largura fixa (centrada no
    // personagem). Se pesPorQuadro = true, a altura se ajusta a cada desenho (base nos pés);
    // se false, todos os quadros da linha usam a mesma altura.
    private TextureRegion[] fatiarLinha(Texture tex, Pixmap p, float primeiroCentro, float passo,
                                        int quantidade, float topo, float base, float sx, float sy,
                                        boolean pesPorQuadro) {

        int[] xs0 = new int[quantidade];
        int[] xs1 = new int[quantidade];
        int[] minYs = new int[quantidade];
        int[] maxYs = new int[quantidade];
        boolean[] valido = new boolean[quantidade];

        int y0 = Math.max(0, Math.round(topo * sy));
        int y1 = Math.min(p.getHeight(), Math.round(base * sy));

        for (int i = 0; i < quantidade; i++) {

            float centro = primeiroCentro + passo * i;

            int x0 = Math.max(0, Math.round((centro - MEIA_CELULA) * sx) + 1);
            int x1 = Math.min(p.getWidth(), Math.round((centro + MEIA_CELULA) * sx) + 1);

            // Procura a primeira e a última linha com pixels visíveis
            int minY = y1;
            int maxY = y0;

            for (int y = y0; y < y1; y++) {
                for (int x = x0; x < x1; x++) {
                    if ((p.getPixel(x, y) & 0xff) > 40) {
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }

            valido[i] = maxY >= minY;

            if (!valido[i]) {
                minY = y0;
                maxY = y1 - 1;
            }

            xs0[i] = x0;
            xs1[i] = x1;
            minYs[i] = minY;
            maxYs[i] = maxY;
        }

        // Altura única para a linha toda
        if (!pesPorQuadro) {

            int menor = y1;
            int maior = y0;

            for (int i = 0; i < quantidade; i++) {
                if (!valido[i]) continue;
                if (minYs[i] < menor) menor = minYs[i];
                if (maxYs[i] > maior) maior = maxYs[i];
            }

            if (maior >= menor) {
                for (int i = 0; i < quantidade; i++) {
                    minYs[i] = menor;
                    maxYs[i] = maior;
                }
            }
        }

        TextureRegion[] quadros = new TextureRegion[quantidade];

        for (int i = 0; i < quantidade; i++) {
            quadros[i] = new TextureRegion(tex, xs0[i], minYs[i], xs1[i] - xs0[i], maxYs[i] - minYs[i] + 1);
        }

        return quadros;
    }

    // Torna transparente o fundo branco que está ligado às bordas da imagem
    static void removerFundoBranco(Pixmap p) {

        int w = p.getWidth();
        int h = p.getHeight();

        // Se o canto já é transparente, não precisa fazer nada
        if ((p.getPixel(0, 0) & 0xff) < 128) {
            return;
        }

        boolean[] marcado = new boolean[w * h];
        int[] pilha = new int[w * h];
        int topo = 0;

        for (int x = 0; x < w; x++) {
            topo = empilhar(p, marcado, pilha, topo, x, 0);
            topo = empilhar(p, marcado, pilha, topo, x, h - 1);
        }
        for (int y = 0; y < h; y++) {
            topo = empilhar(p, marcado, pilha, topo, 0, y);
            topo = empilhar(p, marcado, pilha, topo, w - 1, y);
        }

        while (topo > 0) {

            int i = pilha[--topo];
            int x = i % w;
            int y = i / w;

            p.drawPixel(x, y, 0);

            topo = empilhar(p, marcado, pilha, topo, x + 1, y);
            topo = empilhar(p, marcado, pilha, topo, x - 1, y);
            topo = empilhar(p, marcado, pilha, topo, x, y + 1);
            topo = empilhar(p, marcado, pilha, topo, x, y - 1);
        }
    }

    static int empilhar(Pixmap p, boolean[] marcado, int[] pilha, int topo, int x, int y) {

        if (x < 0 || y < 0 || x >= p.getWidth() || y >= p.getHeight()) return topo;

        int i = y * p.getWidth() + x;

        if (marcado[i]) return topo;

        int c = p.getPixel(x, y);
        int r = (c >>> 24) & 0xff;
        int g = (c >>> 16) & 0xff;
        int b = (c >>> 8) & 0xff;

        if (r < 232 || g < 232 || b < 232) return topo;

        marcado[i] = true;
        pilha[topo++] = i;
        return topo;
    }

    // Carrega uma imagem e troca o magenta (#FF00FF) por transparência.
    // recuperarBrilho = true: o brilho branco que se mistura com o magenta (rosa claro)
    // vira branco semitransparente, em vez de ficar como um disco rosa.
    private Texture carregarSemMagenta(String caminho, boolean recuperarBrilho) {
        Pixmap original = new Pixmap(Gdx.files.internal(caminho));
        Pixmap pixmap = new Pixmap(original.getWidth(), original.getHeight(), Pixmap.Format.RGBA8888);
        pixmap.drawPixmap(original, 0, 0);
        original.dispose();

        pixmap.setBlending(Pixmap.Blending.None);
        Color cor = new Color();

        for (int y = 0; y < pixmap.getHeight(); y++) {
            for (int x = 0; x < pixmap.getWidth(); x++) {
                Color.rgba8888ToColor(cor, pixmap.getPixel(x, y));

                if (recuperarBrilho && cor.r > 0.85f && cor.b > 0.85f) {

                    // pixel = mistura de magenta com branco; o verde diz quanto é branco
                    float alfa = cor.g < 0.06f ? 0f : cor.g;

                    pixmap.drawPixel(x, y, Color.rgba8888(1f, 1f, 1f, alfa));

                } else if (cor.r > 0.8f && cor.b > 0.8f && cor.g < 0.35f) {

                    pixmap.drawPixel(x, y, 0);
                }
            }
        }

        Texture textura = new Texture(pixmap);
        pixmap.dispose();
        return textura;
    }

    // Círculo de luz macio (transparente nas bordas)
    private Texture criarTexturaBrilho() {

        int tam = 64;

        Pixmap p = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);
        p.setBlending(Pixmap.Blending.None);

        float c = (tam - 1) / 2f;

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float dx = (x - c) / (tam / 2f);
                float dy = (y - c) / (tam / 2f);
                float d = (float) Math.sqrt(dx * dx + dy * dy);

                float a = Math.max(0f, 1f - d);
                a = a * a;

                p.drawPixel(x, y, Color.rgba8888(0.8f, 0.65f, 1f, a));
            }
        }

        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return t;
    }

    // Bolinha roxa das tentativas de teletransporte
    private Texture criarTexturaBolinha() {

        Pixmap p = new Pixmap(32, 32, Pixmap.Format.RGBA8888);

        p.setColor(0.30f, 0.08f, 0.50f, 1f);
        p.fillCircle(16, 16, 15);

        p.setColor(0.62f, 0.28f, 0.95f, 1f);
        p.fillCircle(16, 16, 12);

        p.setColor(0.85f, 0.65f, 1f, 1f);
        p.fillCircle(12, 12, 3);

        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return t;
    }

    private Texture criarTexturaPixel() {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(1, 1, 1, 1);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    // ---------- INVENTÁRIO NA TELA ----------

    // 3 quadrados na vertical à esquerda e centralizados. A base da pilha fica
    // no quadrado de baixo e o topo (o poder que o X usa) tem a borda dourada.
    private void desenharInventario(float esquerda) {

        int capacidade = inventario.capacidade();
        float alturaTotal = capacidade * SLOT_TAM + (capacidade - 1) * SLOT_ESPACO;
        float baseY = camera.position.y - alturaTotal / 2;
        float x = esquerda + SLOT_MARGEM;

        for (int i = 0; i < capacidade; i++) {

            float y = baseY + i * (SLOT_TAM + SLOT_ESPACO);
            boolean ehTopo = (i == inventario.tamanho() - 1);

            // borda e fundo
            batch.setColor(ehTopo ? COR_BORDA_TOPO : COR_BORDA);
            batch.draw(texPixel, x - 4, y - 4, SLOT_TAM + 8, SLOT_TAM + 8);
            batch.setColor(COR_FUNDO_SLOT);
            batch.draw(texPixel, x, y, SLOT_TAM, SLOT_TAM);
            batch.setColor(Color.WHITE);

            // sprite do poder (slot vazio não desenha nada)
            Poder poder = inventario.obter(i);
            if (poder != null) {
                Animation<TextureRegion> icone = iconeDoPoder(poder.getTipo());
                if (icone != null) {
                    batch.draw(icone.getKeyFrame(tempoIcones),
                        x + 8, y + 8, SLOT_TAM - 16, SLOT_TAM - 16);
                }
            }
        }
    }

    // ---------- MENU DE PAUSA (ESC) ----------
    private static final String[] OPCOES_PAUSA = {
        "Voltar ao mapa", "Salvar jogo", "Voltar ao menu principal"
    };
    private static final float BOTAO_LARGURA = 560;
    private static final float BOTAO_ALTURA = 64;
    private static final float BOTAO_ESPACO = 20;
    private static final Color COR_BOTAO = new Color(0.12f, 0.15f, 0.22f, 1f);
    private static final Color COR_BOTAO_SEL = new Color(0.20f, 0.35f, 0.55f, 1f);

    private boolean pausado = false;
    private int opcaoPausa = 0;
    private TextureRegion ultimoQuadroMago;   // quadro do mago congelado durante a pausa
    private BitmapFont fontePausa;
    private final GlyphLayout layoutPausa = new GlyphLayout();

    // ---------- BAÚ ----------

    // Começa a animação de abrir o baú (só acontece uma vez)
    private void abrirBau() {
        if (!bauAbrindo) {
            bauAbrindo = true;
            tempoBau = 0;
        }
    }

    // Retângulo do mago x retângulo do baú
    private boolean colideComBau() {
        return magoX < bauX + bauLargura
            && magoX + hitLargura > bauX
            && magoY < bauY + bauAltura
            && magoY + hitAltura > bauY;
    }

    // faza camera seguir o mago sem sair pra fora do mundo
    private void atualizarCamera() {

        float alvo = (estadoTP == EstadoTeleporte.ESCOLHENDO)
            ? cursorX
            : magoX + hitLargura / 2;

        float metade = VIEW_LARGURA / 2;

        camera.position.x = Math.max(metade, Math.min(mundoLargura - metade, alvo));

        float alvoY = (estadoTP == EstadoTeleporte.ESCOLHENDO) ? cursorY : magoY;
        float metadeY = VIEW_ALTURA / 2;
        camera.position.y = Math.max(metadeY, Math.min(mundoAltura - metadeY, alvoY));
        camera.update();
    }

    // Gasta uma carga do poder do topo; se acabou, ele sai da pilha.
    // Serve para qualquer poder: não sabe qual é.
    private void consumirTopo() {
        Poder topo = inventario.topo();
        if (topo == null) {
            return;
        }
        topo.gastarCarga();
        if (topo.estaEsgotado()) {
            inventario.desempilhar();
        }
        Gdx.app.log("INVENTARIO", "itens: " + inventario.tamanho());   // TEMPORÁRIO
    }

    // ---------- MENU DE PAUSA ----------

    private String mensagemPausa = "";

    private float topoMenuPausa() {
        float total = OPCOES_PAUSA.length * BOTAO_ALTURA
            + (OPCOES_PAUSA.length - 1) * BOTAO_ESPACO;
        return camera.position.y + total / 2;
    }

    private float botaoX() {
        return camera.position.x - BOTAO_LARGURA / 2;
    }

    private float botaoY(int i) {
        return topoMenuPausa() - BOTAO_ALTURA - i * (BOTAO_ALTURA + BOTAO_ESPACO);
    }

    // Setas e ENTER; mouse: passar por cima seleciona, clicar executa
    private void atualizarMenuPausa() {

        int n = OPCOES_PAUSA.length;

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP))   opcaoPausa = (opcaoPausa + n - 1) % n;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) opcaoPausa = (opcaoPausa + 1) % n;

        Vector2 mouse = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        boolean mouseMexeu = Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0;

        int sobre = -1;
        for (int i = 0; i < n; i++) {
            float y = botaoY(i);
            if (mouse.x >= botaoX() && mouse.x <= botaoX() + BOTAO_LARGURA
                && mouse.y >= y && mouse.y <= y + BOTAO_ALTURA) {
                sobre = i;
            }
        }

        if (sobre >= 0 && mouseMexeu) {
            opcaoPausa = sobre;
        }

        boolean clicou = Gdx.input.justTouched() && sobre >= 0;
        if (clicou) {
            opcaoPausa = sobre;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || clicou) {
            executarOpcaoPausa(opcaoPausa);
        }
    }

    private void executarOpcaoPausa(int opcao) {
        switch (opcao) {
            case 0:
                game.setScreen(new MapaScreen(game));
                break;
            case 1:
                try {
                    game.salvarJogo();
                    mensagemPausa = "Jogo salvo!";
                } catch (IOException e) {
                    mensagemPausa = "Erro ao salvar o jogo";
                    Gdx.app.error("SAVE", "falha ao salvar", e);
                }
                break;
            case 2:
                game.setScreen(new MenuScreen(game));
                break;
        }
    }

    private void desenharMenuPausa(float esquerda) {

        // escurece o jogo parado
        batch.setColor(0, 0, 0, 0.6f);
        batch.draw(texPixel, esquerda, camera.position.y - VIEW_ALTURA / 2,
            VIEW_LARGURA, VIEW_ALTURA);
        batch.setColor(Color.WHITE);

        // título
        layoutPausa.setText(fontePausa, "PAUSADO");
        fontePausa.draw(batch, layoutPausa,
            camera.position.x - layoutPausa.width / 2,
            topoMenuPausa() + 80);

        // botões
        for (int i = 0; i < OPCOES_PAUSA.length; i++) {

            float y = botaoY(i);

            batch.setColor(i == opcaoPausa ? COR_BOTAO_SEL : COR_BOTAO);
            batch.draw(texPixel, botaoX(), y, BOTAO_LARGURA, BOTAO_ALTURA);
            batch.setColor(Color.WHITE);

            layoutPausa.setText(fontePausa, OPCOES_PAUSA[i]);
            fontePausa.draw(batch, layoutPausa,
                camera.position.x - layoutPausa.width / 2,
                y + (BOTAO_ALTURA + layoutPausa.height) / 2);
        }

        if (!mensagemPausa.isEmpty()) {
            layoutPausa.setText(fontePausa, mensagemPausa);
            fontePausa.draw(batch, layoutPausa,
                camera.position.x - layoutPausa.width / 2,
                botaoY(OPCOES_PAUSA.length - 1) - 30);
        }
    }

    // Sprite de cada tipo de poder (o fogo ganha um case quando existir)
    private Animation<TextureRegion> iconeDoPoder(Poder.Tipo tipo) {
        switch (tipo) {
            case TELEPORTE:
                return animacaoItem;
            default:
                return null;
        }
    }

    @Override
    public void hide() {
        Gdx.app.postRunnable(this::dispose);   // libera depois da troca de tela
    }

    // 5. DISPOSE
    @Override
    public void dispose() {

        batch.dispose();

        chao.dispose();

        rendererMapa.dispose();

        mapa.dispose();

        background.dispose();

        magoSheet.dispose();

        bauSheet.dispose();

        teleporteSheet.dispose();

        texBrilho.dispose();

        texBolinha.dispose();

        texPixel.dispose();

        fontePausa.dispose();

        combate.dispose();
    }
}
