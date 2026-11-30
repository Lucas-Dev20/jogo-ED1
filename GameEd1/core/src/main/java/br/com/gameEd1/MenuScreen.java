package br.com.gameEd1;

import br.com.gameEd1.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Aqui é o menu principal com algumas opções */
public class MenuScreen extends ScreenAdapter {
    private Main game;
    private Stage stage;
    private Skin skin;

    private Texture backgroundTexture;

    // Botao de estrela (poderes e armas)
    private static final float TAMANHO_ESTRELA = 56;
    private static final float MARGEM_DIREITA = 40;
    private static final String[] DESENHO = {
        "......#......",
        ".....#o#.....",
        ".....#o#.....",
        "....#ooo#....",
        "#####ooo#####",
        "#ooooooooooo#",
        ".##ooooooo##.",
        "...#ooooo#...",
        "...#ooooo#...",
        "..#ooo#ooo#..",
        "..#oo#.#oo#..",
        ".#o##...##o#.",
        ".##.......##."
    };

    private static final int MARGEM = 2; // espaco para o brilho
    private Texture estrelaTexture;
    private ImageButton botaoPoderes;
    private Table tabelaMenu;
    private TextButton botaoOpcoes;

    // true enquanto a PoderesScreen usa a skin e o fundo deste menu
    private boolean mantemRecursos = false;

    public MenuScreen(Main game) {
        this.game = game;

        // Cria a interface
        stage = new Stage(new ScreenViewport());

        //Pegando a imagem do Background
        backgroundTexture = new Texture(
            Gdx.files.internal("ceuAzul.png")
        );

        // Cria os estilos dos componentes
        skin = criarSkin();

        // Monta o menu
        criarMenu();
    }

    static Skin criarSkin() {
        Skin skin = new Skin();

        // Fonte padrão
        BitmapFont fonte = new BitmapFont();
        fonte.getData().setScale(2);

        skin.add("default", fonte);

        // Estilo do Label
        Label.LabelStyle estiloLabel = new Label.LabelStyle();

        estiloLabel.font = fonte;
        estiloLabel.fontColor = Color.WHITE;

        skin.add("default", estiloLabel);

        // Texturas dos botões
        Texture normal = criarTextura(
            new Color(0.12f, 0.15f, 0.22f, 1)
        );

        Texture hover = criarTextura(
            new Color(0.20f, 0.35f, 0.55f, 1)
        );

        Texture pressionado = criarTextura(
            new Color(0.08f, 0.10f, 0.16f, 1)
        );

        skin.add("normal", normal);
        skin.add("hover", hover);
        skin.add("pressionado", pressionado);

        // Estilo dos botões
        TextButton.TextButtonStyle estilo =
            new TextButton.TextButtonStyle();

        estilo.up = new TextureRegionDrawable(
            new TextureRegion(normal)
        );

        estilo.over = new TextureRegionDrawable(
            new TextureRegion(hover)
        );

        estilo.down = new TextureRegionDrawable(
            new TextureRegion(pressionado)
        );

        estilo.font = fonte;
        estilo.fontColor = Color.WHITE;

        skin.add("default", estilo);

        return skin;
    }

    static Texture criarTextura(Color cor) {
        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixmap.setColor(cor);
        pixmap.fill();

        Texture textura = new Texture(pixmap);

        pixmap.dispose();

        return textura;
    }

    private void criarMenu() {

        // Imagem de fundo
        Image background = new Image(backgroundTexture);
        background.setFillParent(true);
        background.setScaling(Scaling.stretch);

        stage.addActor(background);

        // Organiza os elementos
        Table tabela = new Table();

        tabela.setFillParent(true);

        stage.addActor(tabela);

        // Título
        Label titulo = new Label(
            "MEU JOGO",
            skin
        );

        titulo.setFontScale(3);

        TextButton jogar = new TextButton("JOGAR", skin);

        // Evento do botão JOGAR
        jogar.addListener(
            new com.badlogic.gdx.scenes.scene2d.utils
                .ChangeListener() {

                @Override
                public void changed(
                    ChangeEvent event,
                    com.badlogic.gdx.scenes.scene2d.Actor actor
                ) {

                    // Abre a tela de slots de save
                    game.setScreen(new TelaDeSlots(game));
                }
            }
        );



        TextButton opcoes = new TextButton(
            "OPCOES", skin
        );

        TextButton sair = new TextButton(
            "SAIR", skin
        );

        // Espaçamento e organização
        tabela.add(titulo).padBottom(70);
        tabela.row();

        tabela.add(jogar)
            .width(300)
            .height(65)
            .padBottom(20);

        tabela.row();

        tabela.add(opcoes)
            .width(300)
            .height(65)
            .padBottom(20);

        tabela.row();

        tabela.add(sair)
            .width(300)
            .height(65);

        // Evento do botão OPCOES
        opcoes.addListener(
            new com.badlogic.gdx.scenes.scene2d.utils
                .ChangeListener() {

                @Override
                public void changed(
                    ChangeEvent event,
                    com.badlogic.gdx.scenes.scene2d.Actor actor
                ) {
                    Gdx.app.log("MENU", "Abrir opcoes");
                }
            }
        );

        // Evento do botão SAIR
        sair.addListener(
            new com.badlogic.gdx.scenes.scene2d.utils
                .ChangeListener() {

                @Override
                public void changed(
                    ChangeEvent event,
                    com.badlogic.gdx.scenes.scene2d.Actor actor
                ) {
                    Gdx.app.exit();
                }
            }
        );

        tabelaMenu = tabela;
        botaoOpcoes = opcoes;
        criarBotaoPoderes();
    }

    private void criarBotaoPoderes() {
        estrelaTexture = criarEstrela();

        // Mesmas cores dos outros botoes do menu
        ImageButton.ImageButtonStyle estilo = new ImageButton.ImageButtonStyle();
        TextButton.TextButtonStyle base = skin.get(TextButton.TextButtonStyle.class);
        estilo.up = base.up;
        estilo.over = base.over;
        estilo.down = base.down;
        estilo.imageUp = new TextureRegionDrawable(new TextureRegion(estrelaTexture));

        botaoPoderes = new ImageButton(estilo);
        botaoPoderes.setSize(TAMANHO_ESTRELA, TAMANHO_ESTRELA);
        botaoPoderes.getImageCell().size(51); // 17 pixels x 3

        botaoPoderes.addListener(
            new com.badlogic.gdx.scenes.scene2d.utils
                .ChangeListener() {

                @Override
                public void changed(
                    ChangeEvent event,
                    com.badlogic.gdx.scenes.scene2d.Actor actor
                ) {
                    mantemRecursos = true; // a PoderesScreen vai usar a skin e o fundo deste menu
                    game.setScreen(new PoderesScreen(
                        game, MenuScreen.this, skin, backgroundTexture
                    ));
                }
            }
        );

        stage.addActor(botaoPoderes);
    }

    // Gera por codigo a estrela pixelada com um brilho suave
    private Texture criarEstrela() {
        int lado = DESENHO.length + MARGEM * 2;

        Pixmap pixmap = new Pixmap(lado, lado, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);

        Color borda = new Color(0.95f, 0.62f, 0.12f, 1);
        Color miolo = new Color(1f, 0.90f, 0.35f, 1);
        Color brilhoForte = new Color(1f, 0.85f, 0.35f, 0.35f);
        Color brilhoFraco = new Color(1f, 0.85f, 0.35f, 0.14f);

        for (int y = 0; y < lado; y++) {
            for (int x = 0; x < lado; x++) {
                char pixel = pixelEm(x - MARGEM, y - MARGEM);

                if (pixel == '#') {
                    pixmap.setColor(borda);
                } else if (pixel == 'o') {
                    pixmap.setColor(miolo);
                } else if (temVizinho(x - MARGEM, y - MARGEM, 1)) {
                    pixmap.setColor(brilhoForte);
                } else if (temVizinho(x - MARGEM, y - MARGEM, 2)) {
                    pixmap.setColor(brilhoFraco);
                } else {
                    pixmap.setColor(Color.CLEAR);
                }

                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);
        textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pixmap.dispose();

        return textura;
    }

    private char pixelEm(int x, int y) {
        if (y < 0 || y >= DESENHO.length || x < 0 || x >= DESENHO[y].length()) {
            return '.';
        }

        return DESENHO[y].charAt(x);
    }

    private boolean temVizinho(int x, int y, int distancia) {
        for (int dy = -distancia; dy <= distancia; dy++) {
            for (int dx = -distancia; dx <= distancia; dx++) {
                if (Math.abs(dx) + Math.abs(dy) <= distancia
                    && pixelEm(x + dx, y + dy) != '.') {
                    return true;
                }
            }
        }

        return false;
    }

    // Lado direito, no meio do espaco entre o botao OPCOES e o fim da tela
    private void posicionarBotaoPoderes() {
        tabelaMenu.validate();

        float y = (botaoOpcoes.getY() - TAMANHO_ESTRELA) / 2;

        botaoPoderes.setPosition(
            Math.round(stage.getWidth() - TAMANHO_ESTRELA - MARGEM_DIREITA),
            Math.round(Math.max(0, y))
        );
    }

    @Override
    public void show() {
        // Permite que o Stage receba os cliques
        Gdx.input.setInputProcessor(stage);
        mantemRecursos = false; // voltou para o menu, o próximo hide() pode descartar de novo
    }

    @Override
    public void render(float delta) {
        // Cor do fundo
        ScreenUtils.clear(
            0.025f, 0.035f, 0.07f, 1
        );

        // Atualiza e desenha a interface
        stage.act(delta);
        stage.draw();
    }

    // Pega o tamanho da tela definidp
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(
            width, height, true
        );
        posicionarBotaoPoderes();
    }

    @Override
    public void hide() {
        // Se a PoderesScreen está usando a skin e o fundo, não descarta agora
        if (!mantemRecursos) {
            Gdx.app.postRunnable(this::dispose);   // libera depois da troca de tela
        }
    }

    // Liberacão de recursos ao sair
    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        backgroundTexture.dispose();
        estrelaTexture.dispose();
    }
}
