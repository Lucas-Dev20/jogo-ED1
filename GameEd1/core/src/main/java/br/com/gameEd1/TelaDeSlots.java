package br.com.gameEd1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Tela com os slots de save: vazio cria um jogo novo, ocupado carrega, APAGAR remove. */
public class TelaDeSlots extends ScreenAdapter {

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Main game;
    private final Stage stage;
    private final Skin skin;
    private final Texture backgroundTexture;

    private final TextButton[] botoesSlot = new TextButton[GerenciadorSave.TOTAL_SLOTS];
    private final TextButton[] botoesApagar = new TextButton[GerenciadorSave.TOTAL_SLOTS];
    private Label mensagem;

    // confirmação de apagar
    private Image fundoDialogo;
    private Table dialogo;
    private Label textoDialogo;
    private int slotParaApagar = 0;

    public TelaDeSlots(Main game) {
        this.game = game;

        stage = new Stage(new ScreenViewport());
        backgroundTexture = new Texture(Gdx.files.internal("ceuAzul.png"));
        skin = MenuScreen.criarSkin();

        criarTela();
        criarDialogo();
        atualizarSlots();
    }

    // ---------- MONTAGEM DA TELA ----------

    private void criarTela() {

        Image background = new Image(backgroundTexture);
        background.setFillParent(true);
        background.setScaling(Scaling.stretch);
        stage.addActor(background);

        Table tabela = new Table();
        tabela.setFillParent(true);
        stage.addActor(tabela);

        Label titulo = new Label("ESCOLHA UM SAVE", skin);
        titulo.setFontScale(2.5f);
        tabela.add(titulo).colspan(2).padBottom(50);
        tabela.row();

        for (int i = 0; i < GerenciadorSave.TOTAL_SLOTS; i++) {

            final int slot = i + 1;

            botoesSlot[i] = new TextButton("", skin);
            botoesSlot[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    abrirSlot(slot);
                }
            });

            botoesApagar[i] = new TextButton("APAGAR", skin);
            botoesApagar[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    pedirConfirmacao(slot);
                }
            });

            tabela.add(botoesSlot[i]).width(620).height(80).padBottom(20);
            tabela.add(botoesApagar[i]).width(170).height(80).padBottom(20).padLeft(16);
            tabela.row();
        }

        // mensagem de erro (vazia enquanto não há erro)
        mensagem = new Label("", skin);
        mensagem.setColor(1f, 0.45f, 0.45f, 1f);
        tabela.add(mensagem).colspan(2).padBottom(10);
        tabela.row();

        TextButton voltar = new TextButton("VOLTAR", skin);
        voltar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MenuScreen(game));
            }
        });
        tabela.add(voltar).colspan(2).width(300).height(65).padTop(10);
    }

    private void criarDialogo() {

        // fundo escuro que também bloqueia os cliques nos slots
        Texture escuro = MenuScreen.criarTextura(new Color(0, 0, 0, 0.7f));
        skin.add("escuro", escuro);   // o skin libera a textura no dispose

        fundoDialogo = new Image(new TextureRegionDrawable(new TextureRegion(escuro)));
        fundoDialogo.setFillParent(true);

        dialogo = new Table();
        dialogo.setFillParent(true);

        textoDialogo = new Label("", skin);

        TextButton sim = new TextButton("SIM, APAGAR", skin);
        sim.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                confirmarApagar();
            }
        });

        TextButton nao = new TextButton("CANCELAR", skin);
        nao.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                mostrarDialogo(false);
            }
        });

        dialogo.add(textoDialogo).colspan(2).padBottom(30);
        dialogo.row();
        dialogo.add(sim).width(280).height(65).padRight(20);
        dialogo.add(nao).width(280).height(65);

        stage.addActor(fundoDialogo);
        stage.addActor(dialogo);
        mostrarDialogo(false);
    }

    // ---------- AÇÕES ----------

    // Atualiza o texto de cada slot e mostra o APAGAR só onde existe save
    private void atualizarSlots() {

        GerenciadorSave gerenciador = game.getGerenciadorSave();

        for (int i = 0; i < GerenciadorSave.TOTAL_SLOTS; i++) {

            int slot = i + 1;

            if (!gerenciador.existe(slot)) {
                botoesSlot[i].setText("SLOT " + slot + "  -  VAZIO");
                botoesApagar[i].setVisible(false);
                continue;
            }

            botoesApagar[i].setVisible(true);   // um save inválido também pode ser apagado

            try {
                DadosDoSave dados = gerenciador.carregar(slot);
                botoesSlot[i].setText("SLOT " + slot + "  -  " + formatarData(dados.salvoEm));
            } catch (IOException e) {
                botoesSlot[i].setText("SLOT " + slot + "  -  SAVE INVALIDO");
            }
        }
    }

    // Slot vazio: cria jogo novo. Slot ocupado: carrega. Depois abre o mapa.
    private void abrirSlot(int slot) {
        try {
            if (game.getGerenciadorSave().existe(slot)) {
                game.carregarJogo(slot);
            } else {
                game.novoJogo(slot);
            }
            game.setScreen(new MapaScreen(game));

        } catch (IOException e) {
            mensagem.setText("Erro no SLOT " + slot + ". Se ele ja existe, apague e crie de novo.");
            Gdx.app.error("SAVE", "falha ao abrir o slot " + slot, e);
        }
    }

    private void pedirConfirmacao(int slot) {
        slotParaApagar = slot;
        textoDialogo.setText("Apagar o SLOT " + slot + "?  Isso nao pode ser desfeito.");
        mostrarDialogo(true);
    }

    private void confirmarApagar() {
        try {
            game.getGerenciadorSave().apagar(slotParaApagar);
            mensagem.setText("");
        } catch (IOException e) {
            mensagem.setText("Nao foi possivel apagar o SLOT " + slotParaApagar + ".");
            Gdx.app.error("SAVE", "falha ao apagar o slot " + slotParaApagar, e);
        }
        mostrarDialogo(false);
        atualizarSlots();
    }

    private void mostrarDialogo(boolean visivel) {
        fundoDialogo.setVisible(visivel);
        dialogo.setVisible(visivel);
    }

    private String formatarData(long milissegundos) {
        LocalDateTime data = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(milissegundos), ZoneId.systemDefault());
        return data.format(FORMATO_DATA);
    }

    // ---------- CICLO DE VIDA ----------

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.025f, 0.035f, 0.07f, 1);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.app.postRunnable(this::dispose);   // libera depois da troca de tela
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        backgroundTexture.dispose();
    }
}
