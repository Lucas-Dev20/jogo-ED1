package br.com.gameEd1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Tela mostrada quando a vida do mago chega a 0. */
public class GameOverScreen extends ScreenAdapter {

    private static final float VIEW_LARGURA = 1280;
    private static final float VIEW_ALTURA = 720;

    private static final float BOTAO_LARGURA = 560;
    private static final float BOTAO_ALTURA = 64;
    private static final float BOTAO_ESPACO = 20;

    private static final float TEMPO_FADE = 0.8f;     // segundos até a tela aparecer por completo
    private static final float TEMPO_TRAVA = 0.6f;    // ignora teclas/cliques no começo (evita apertar sem querer)

    private static final Color COR_BOTAO = new Color(0.20f, 0.08f, 0.08f, 1f);
    private static final Color COR_BOTAO_SEL = new Color(0.60f, 0.15f, 0.15f, 1f);

    private static final String[] OPCOES = {
        "Tentar novamente", "Voltar ao mapa", "Menu principal"
    };

    private final Main game;
    private final NoFase no;      // a fase em que o mago morreu (para tentar de novo)

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Texture texPixel;
    private BitmapFont fonteTitulo;
    private BitmapFont fonteBotao;
    private final GlyphLayout layout = new GlyphLayout();

    private int opcao = 0;
    private float tempo = 0;

    public GameOverScreen(Main game, NoFase no) {
        this.game = game;
        this.no = no;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_LARGURA, VIEW_ALTURA, camera);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(1, 1, 1, 1);
        p.fill();
        texPixel = new Texture(p);
        p.dispose();

        fonteTitulo = new BitmapFont();
        fonteTitulo.getData().setScale(6);
        fonteBotao = new BitmapFont();
        fonteBotao.getData().setScale(2);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {

        tempo += delta;

        if (tempo >= TEMPO_TRAVA) {
            atualizarEntrada();
        }

        ScreenUtils.clear(0.05f, 0, 0, 1);

        float aparecer = Math.min(1f, tempo / TEMPO_FADE);   // 0 -> 1

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // fundo vermelho escuro que vai surgindo
        batch.setColor(0.35f, 0, 0, 0.9f * aparecer);
        batch.draw(texPixel, 0, 0, VIEW_LARGURA, VIEW_ALTURA);
        batch.setColor(Color.WHITE);

        // título
        fonteTitulo.setColor(0.9f, 0.1f, 0.1f, aparecer);
        layout.setText(fonteTitulo, "GAME OVER");
        fonteTitulo.draw(batch, layout, (VIEW_LARGURA - layout.width) / 2, VIEW_ALTURA - 130);

        // botões
        for (int i = 0; i < OPCOES.length; i++) {

            float y = botaoY(i);

            Color base = (i == opcao) ? COR_BOTAO_SEL : COR_BOTAO;
            batch.setColor(base.r, base.g, base.b, aparecer);
            batch.draw(texPixel, botaoX(), y, BOTAO_LARGURA, BOTAO_ALTURA);
            batch.setColor(Color.WHITE);

            fonteBotao.setColor(1, 1, 1, aparecer);
            layout.setText(fonteBotao, OPCOES[i]);
            fonteBotao.draw(batch, layout,
                (VIEW_LARGURA - layout.width) / 2,
                y + (BOTAO_ALTURA + layout.height) / 2);
        }

        batch.end();
    }

    private float botaoX() {
        return (VIEW_LARGURA - BOTAO_LARGURA) / 2;
    }

    private float botaoY(int i) {
        float total = OPCOES.length * BOTAO_ALTURA + (OPCOES.length - 1) * BOTAO_ESPACO;
        float topo = VIEW_ALTURA / 2 + total / 2 - 60;
        return topo - BOTAO_ALTURA - i * (BOTAO_ALTURA + BOTAO_ESPACO);
    }

    // Setas e ENTER; mouse: passar por cima seleciona, clicar executa
    private void atualizarEntrada() {

        int n = OPCOES.length;

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP))   opcao = (opcao + n - 1) % n;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) opcao = (opcao + 1) % n;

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
            opcao = sobre;
        }

        boolean clicou = Gdx.input.justTouched() && sobre >= 0;
        if (clicou) {
            opcao = sobre;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || clicou) {
            executar(opcao);
        }
    }

    private void executar(int escolhida) {
        switch (escolhida) {
            case 0:
                game.setScreen(new Fase(game, no));       // recomeça a fase
                break;
            case 1:
                game.setScreen(new MapaScreen(game));
                break;
            case 2:
                game.setScreen(new MenuScreen(game));
                break;
        }
    }

    @Override
    public void hide() {
        Gdx.app.postRunnable(this::dispose);   // libera depois da troca de tela
    }

    @Override
    public void dispose() {
        batch.dispose();
        texPixel.dispose();
        fonteTitulo.dispose();
        fonteBotao.dispose();
    }
}
