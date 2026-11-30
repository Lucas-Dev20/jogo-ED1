package br.com.gameEd1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MapaScreen extends ScreenAdapter {

    // CONFIRA estes dois nomes com os arquivos da sua pasta assets
    private static final String IMAGEM_MAPA = "sprites/mapa.jpg";
    private static final String IMAGEM_MAGO = "sprites/magoMapa.jpg";

    // Tamanho da imagem do mapa; as coordenadas abaixo usam essa medida
    private static final float LARGURA = 1376;
    private static final float ALTURA = 768;

    private static final float ALTURA_MAGO = 80;
    private static final float VELOCIDADE = 300;      // pixels por segundo
    private static final float RAIO_CLIQUE = 70;
    private static final float TEMPO_MENSAGEM = 2;    // segundos

    private final Main game;
    private final ListaFases fases = new ListaFases();

    private SpriteBatch batch;
    private Viewport viewport;
    private Texture mapa;
    private Texture mago;
    private Texture fundoTexto;
    private BitmapFont fonte;
    private final GlyphLayout layout = new GlyphLayout();

    // Posição desenhada do mago (coordenadas da imagem, y para baixo)
    private float magoX;
    private float magoY;

    // Caminhada em andamento
    private float[] caminho;          // pontos {x, y, x, y, ...}; null = parado
    private int ponto;                // índice do próximo ponto
    private NoFase destinoClicado;    // local clicado; null se andou pelas setas

    private float tempoMensagem = 0;
    private boolean abrirFase = false;

    public MapaScreen(Main game) {
        this.game = game;
        criarFases();
    }

    private void criarFases() {
        // nome, x, y do local, trilha até o PRÓXIMO local
        fases.adicionar("Casa do Mago", 112, 655, new float[] {
            135,667, 165,658, 180,630, 176,580, 182,548, 200,515,
            230,480, 258,446, 284,422, 288,393, 285,357, 266,326 });

        fases.adicionar("Floresta", 238, 300, new float[] {
            266,326, 285,357, 288,393, 292,418, 320,426, 355,427,
            385,427, 430,420, 500,410, 555,415, 580,440 });

        fases.adicionar("Cidade", 605, 455, new float[] {
            640,438, 670,412, 730,402, 790,398, 833,398, 880,396 });

        fases.adicionar("Desfiladeiro", 940, 384, new float[] {
            1000,372, 1048,358, 1070,328, 1080,298, 1105,273, 1145,262 });

        fases.adicionar("Hidra", 1205, 262, null);   // último: não há próximo
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        viewport = new FitViewport(LARGURA, ALTURA);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        mapa = new Texture(Gdx.files.internal(IMAGEM_MAPA));
        mapa.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        if (Gdx.files.internal(IMAGEM_MAGO).exists()) {
            mago = new Texture(Gdx.files.internal(IMAGEM_MAGO));
        } else {
            Gdx.app.error("MAPA", "Imagem nao encontrada: " + IMAGEM_MAGO);
            mago = criarMarcador();
        }

        fundoTexto = criarCor(new Color(0, 0, 0, 0.7f));
        fonte = new BitmapFont();
        fonte.getData().setScale(2);

        magoX = fases.getAtual().x;
        magoY = fases.getAtual().y;

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (caminho != null) return true;   // espera o mago chegar

                if (tecla == Input.Keys.RIGHT) avancar();
                else if (tecla == Input.Keys.LEFT) voltar();
                else if (tecla == Input.Keys.ENTER) selecionar();

                return true;
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int dedo, int botao) {
                if (caminho != null) return true;

                Vector2 p = viewport.unproject(new Vector2(telaX, telaY));
                clicar(p.x, ALTURA - p.y);          // converte para y "para baixo"
                return true;
            }
        });
    }

    // ---------- NAVEGAÇÃO ----------

    private void avancar() {
        NoFase origem = fases.getAtual();
        if (!fases.avancar()) return;               // já está na Hidra

        NoFase destino = fases.getAtual();          // é origem.proximo
        int n = origem.trilha.length;

        caminho = new float[n + 2];
        System.arraycopy(origem.trilha, 0, caminho, 0, n);
        caminho[n] = destino.x;
        caminho[n + 1] = destino.y;
        ponto = 0;
        tempoMensagem = 0;
    }

    private void voltar() {
        if (!fases.voltar()) return;                // já está na Casa do Mago

        NoFase destino = fases.getAtual();          // é origem.anterior
        int n = destino.trilha.length;

        // mesma trilha, lida de trás para frente
        caminho = new float[n + 2];
        for (int i = 0; i < n; i += 2) {
            caminho[i] = destino.trilha[n - 2 - i];
            caminho[i + 1] = destino.trilha[n - 1 - i];
        }
        caminho[n] = destino.x;
        caminho[n + 1] = destino.y;
        ponto = 0;
        tempoMensagem = 0;
    }

    private void clicar(float x, float y) {
        // percorre a lista procurando o local clicado
        for (NoFase no = fases.getPrimeiro(); no != null; no = no.proximo) {
            if (Vector2.dst(x, y, no.x, no.y - ALTURA_MAGO / 3) <= RAIO_CLIQUE) {
                if (no == fases.getAtual()) {
                    selecionar();
                } else {
                    destinoClicado = no;
                    andarAteDestino();
                }
                return;
            }
        }
    }

    // Dá UM passo na lista em direção ao local clicado
    private void andarAteDestino() {
        if (destinoClicado.id > fases.getAtual().id) avancar();
        else voltar();
    }

    private void selecionar() {
        // liberadas: Casa do Mago (id 1) e Floresta (id 2)
        if (fases.getAtual() == fases.getPrimeiro()) {
           abrirFase = true;                       // troca de tela no render
        } else {
            tempoMensagem = TEMPO_MENSAGEM;
        }
    }

    private void moverMago(float delta) {
        float passo = VELOCIDADE * delta;

        while (caminho != null && passo > 0) {
            float dx = caminho[ponto] - magoX;
            float dy = caminho[ponto + 1] - magoY;
            float distancia = (float) Math.sqrt(dx * dx + dy * dy);

            if (distancia > passo) {
                magoX += dx / distancia * passo;
                magoY += dy / distancia * passo;
                return;
            }

            magoX = caminho[ponto];
            magoY = caminho[ponto + 1];
            passo -= distancia;
            ponto += 2;

            if (ponto >= caminho.length) chegar();
        }
    }

    private void chegar() {
        caminho = null;
        if (destinoClicado == null) return;

        if (destinoClicado == fases.getAtual()) {
            destinoClicado = null;
            selecionar();
        } else {
            andarAteDestino();
        }
    }

    // ---------- DESENHO ----------

    @Override
    public void render(float delta) {
        moverMago(delta);

        // aqui a unica mudança foi que antes ele so pega a fase inicial agora ele pegue a fase que escolher no nó
        if (abrirFase) {
            //game.setScreen(new Fase(fases.getAtual(), game.getInventario()));
            game.setScreen(new Fase(game, fases.getAtual()));
            return;
        }

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        batch.draw(mapa, 0, 0, LARGURA, ALTURA);

        float larguraMago = ALTURA_MAGO * mago.getWidth() / mago.getHeight();
        batch.draw(mago, magoX - larguraMago / 2, ALTURA - magoY, larguraMago, ALTURA_MAGO);

        if (caminho == null) escrever(fases.getAtual().nome, 50);

        if (tempoMensagem > 0) {
            tempoMensagem -= delta;
            escrever("Indisponível!", ALTURA / 2);
        }

        batch.end();
    }

    // Texto centralizado com uma faixa escura atrás
    private void escrever(String texto, float y) {
        layout.setText(fonte, texto);
        float x = (LARGURA - layout.width) / 2;

        batch.draw(fundoTexto, x - 20, y - layout.height - 15,
            layout.width + 40, layout.height + 30);
        fonte.draw(batch, layout, x, y);
    }

    private Texture criarCor(Color cor) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(cor);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    // Usado só se a imagem do mago não for encontrada
    private Texture criarMarcador() {
        Pixmap p = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        p.setColor(Color.PURPLE);
        p.fillCircle(32, 32, 30);
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
        Gdx.app.postRunnable(this::dispose);        // libera depois da troca de tela
    }

    @Override
    public void dispose() {
        batch.dispose();
        mapa.dispose();
        mago.dispose();
        fundoTexto.dispose();
        fonte.dispose();
    }
}
