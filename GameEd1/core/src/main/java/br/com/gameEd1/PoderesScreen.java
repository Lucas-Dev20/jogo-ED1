package br.com.gameEd1;

import br.com.gameEd1.PoderesScreen.ItemCatalogo.Categoria;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Tela de consulta dos poderes e armas. */
public class PoderesScreen extends ScreenAdapter {

    private final Main game;
    private final MenuScreen menu;
    private final Skin skin;          // pertence ao menu: nao descartar aqui
    private final Stage stage;
    private final Texture branco;

    private final ListaEncadeada itens = criarCatalogo();

    // Uma textura por item com imagem, na mesma ordem do cadastro
    private final Texture[] texturas = new Texture[itens.getTamanho()];

    private Categoria filtro; // null = todos
    private boolean ordemAlfabetica = true;

    private TextField campoBusca;
    private Table tabelaItens;
    private ScrollPane rolagem;

    public PoderesScreen(Main game, MenuScreen menu, Skin skin, Texture fundo) {
        this.game = game;
        this.menu = menu;
        this.skin = skin;

        stage = new Stage(new ScreenViewport());
        branco = criarTexturaBranca();

        carregarTexturas();
        criarInterface(fundo);
        atualizarLista();
    }

    private Texture criarTexturaBranca() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        Texture textura = new Texture(pixmap);
        pixmap.dispose();

        return textura;
    }

    private Drawable cor(float r, float g, float b, float a) {
        return new TextureRegionDrawable(new TextureRegion(branco))
            .tint(new Color(r, g, b, a));
    }

    private void carregarTexturas() {
        int i = 0;

        for (ListaEncadeada.No no = itens.getInicio(); no != null; no = no.getProximo()) {
            String arquivo = no.getItem().getArquivo();

            if (arquivo != null) {
                texturas[i] = new Texture(Gdx.files.internal(arquivo), true);
                texturas[i].setFilter(
                    Texture.TextureFilter.MipMapLinearLinear,
                    Texture.TextureFilter.Linear);
            }

            i++;
        }
    }

    private void criarInterface(Texture fundo) {
        Image background = new Image(fundo);
        background.setFillParent(true);
        background.setScaling(Scaling.stretch);
        stage.addActor(background);

        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.pad(12);
        stage.addActor(raiz);

        Table painel = new Table();
        painel.setBackground(cor(0.03f, 0.05f, 0.10f, 0.85f));
        painel.pad(12);
        raiz.add(painel).grow().maxWidth(760);

        // Cabecalho: titulo e botao X no canto superior direito
        Label titulo = new Label("PODERES E ARMAS", skin);
        titulo.setAlignment(Align.center);

        TextButton fechar = new TextButton("X", skin);
        fechar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                voltarAoMenu();
            }
        });

        Table cabecalho = new Table();
        cabecalho.add().width(44); // equilibra o X para o titulo ficar no centro
        cabecalho.add(titulo).expandX();
        cabecalho.add(fechar).size(44);
        painel.add(cabecalho).growX().padBottom(10);
        painel.row();

        // Campo de busca
        TextField.TextFieldStyle estiloCampo = new TextField.TextFieldStyle();
        estiloCampo.font = skin.getFont("default");
        estiloCampo.fontColor = Color.WHITE;
        estiloCampo.messageFontColor = Color.GRAY;
        estiloCampo.background = cor(0.12f, 0.15f, 0.22f, 1);
        estiloCampo.background.setLeftWidth(12);
        estiloCampo.background.setRightWidth(12);
        estiloCampo.cursor = cor(1, 1, 1, 1);
        estiloCampo.cursor.setMinWidth(2);
        estiloCampo.selection = cor(0.20f, 0.35f, 0.55f, 1);

        campoBusca = new TextField("", estiloCampo);
        campoBusca.setMessageText("Buscar pelo nome...");
        campoBusca.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                atualizarLista();
            }
        });
        painel.add(campoBusca).growX().height(48).padBottom(10);
        painel.row();

        // Filtros e ordenacao
        TextButton.TextButtonStyle estiloFiltro = new TextButton.TextButtonStyle(
            skin.get(TextButton.TextButtonStyle.class));
        estiloFiltro.checked = estiloFiltro.over;
        estiloFiltro.checkedOver = estiloFiltro.over;

        TextButton todos = criarFiltro("TODOS", null, estiloFiltro);
        TextButton poderes = criarFiltro("PODERES", Categoria.PODER, estiloFiltro);
        TextButton armas = criarFiltro("ARMAS", Categoria.ARMA, estiloFiltro);
        new ButtonGroup<TextButton>(todos, poderes, armas); // so um marcado

        final TextButton ordem = new TextButton("ORDEM: A-Z", skin);
        ordem.getLabel().setFontScale(1.4f);
        ordem.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ordemAlfabetica = !ordemAlfabetica;
                ordem.setText(ordemAlfabetica ? "ORDEM: A-Z" : "ORDEM: CADASTRO");
                atualizarLista();
            }
        });

        Table filtros = new Table();
        filtros.defaults().growX().uniformX().height(42).space(8);
        filtros.add(todos);
        filtros.add(poderes);
        filtros.add(armas);
        painel.add(filtros).growX().padBottom(8);
        painel.row();
        painel.add(ordem).width(260).height(36).right().padBottom(8);
        painel.row();

        // Lista com rolagem
        tabelaItens = new Table();
        tabelaItens.top();

        rolagem = new ScrollPane(tabelaItens);
        rolagem.setScrollingDisabled(true, false);
        painel.add(rolagem).grow();
    }

    private TextButton criarFiltro(String texto, final Categoria categoria,
                                   TextButton.TextButtonStyle estilo) {
        final TextButton botao = new TextButton(texto, estilo);
        botao.getLabel().setFontScale(1.4f);

        botao.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (botao.isChecked()) {
                    filtro = categoria;
                    atualizarLista();
                }
            }
        });

        return botao;
    }

    /** Aplica filtro + busca e depois a ordenacao. */
    private void atualizarLista() {
        // A primeira chamada do ButtonGroup acontece antes de a lista existir
        if (tabelaItens == null) {
            return;
        }

        ListaEncadeada resultado = itens.buscar(campoBusca.getText().trim(), filtro);

        if (ordemAlfabetica) {
            resultado.ordenarPorNome(); // ordena a copia; o cadastro nao muda
        }

        tabelaItens.clearChildren();

        if (resultado.estaVazia()) {
            Label aviso = new Label("Nenhum resultado encontrado", skin);
            aviso.setColor(1f, 0.75f, 0.35f, 1);
            aviso.setFontScale(1.5f);
            aviso.setWrap(true);
            aviso.setAlignment(Align.center);
            tabelaItens.add(aviso).growX().padTop(30);
        }

        for (ListaEncadeada.No no = resultado.getInicio(); no != null; no = no.getProximo()) {
            tabelaItens.add(criarCartao(no.getItem())).growX().height(72).padBottom(8);
            tabelaItens.row();
        }

        rolagem.setScrollY(0);
    }

    private Table criarCartao(ItemCatalogo item) {
        Table cartao = new Table();
        cartao.setBackground(cor(0.12f, 0.15f, 0.22f, 1));
        cartao.pad(4, 10, 4, 10);

        Actor icone = criarIcone(item);
        if (icone != null) {
            cartao.add(icone).size(64).padRight(14);
        } else {
            cartao.add().size(64).padRight(14);
        }

        Label nome = new Label(item.getNome(), skin);
        nome.setFontScale(1.6f);
        nome.setEllipsis(true);
        cartao.add(nome).growX().minWidth(0).left();

        Label categoria = new Label(
            item.getCategoria() == Categoria.PODER ? "PODER" : "ARMA", skin);
        categoria.setFontScale(1.1f);
        categoria.setColor(0.55f, 0.75f, 1f, 1);
        cartao.add(categoria).right();

        return cartao;
    }

    private Actor criarIcone(ItemCatalogo item) {
        int i = 0;

        // Posicao do item no cadastro = posicao da sua textura
        for (ListaEncadeada.No no = itens.getInicio(); no != null; no = no.getProximo()) {
            if (no.getItem() == item) {
                break;
            }
            i++;
        }

        if (texturas[i] == null) {
            return null;
        }

        int[][] recortes = item.getFrames();
        TextureRegion[] frames = new TextureRegion[recortes.length];

        for (int f = 0; f < recortes.length; f++) {
            frames[f] = new TextureRegion(texturas[i],
                recortes[f][0], item.getY(), recortes[f][1], item.getAltura());
        }

        return new IconeAnimado(frames);
    }

    private void voltarAoMenu() {
        game.setScreen(menu);

        // Descarta depois que o Stage terminar de tratar o clique
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                dispose();
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        stage.setKeyboardFocus(campoBusca);
        stage.setScrollFocus(rolagem);
    }

    @Override
    public void hide() {
        stage.unfocusAll();
        Gdx.input.setOnscreenKeyboardVisible(false);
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
    public void dispose() {
        stage.dispose();
        branco.dispose();

        for (Texture textura : texturas) {
            if (textura != null) {
                textura.dispose();
            }
        }
    }

    // ===== Cadastro =====

    // Para cadastrar um novo poder ou arma, adicione aqui
    static ListaEncadeada criarCatalogo() {
        ListaEncadeada lista = new ListaEncadeada();

        // Recortes medidos nas imagens: y, altura e {x, largura} de cada frame
        lista.adicionar(new ItemCatalogo("Bola de Fogo", Categoria.PODER,
            "sprites/BolaDeFogo.png", 263, 230, new int[][] {
            {68, 186}, {331, 187}, {594, 176}, {847, 198}, {1134, 151}}));

        lista.adicionar(new ItemCatalogo("Poder Elétrico", Categoria.PODER,
            "sprites/PoderEletrico.png", 136, 235, new int[][] {
            {83, 95}, {281, 207}, {533, 218}, {781, 234},
            {1048, 234}, {1346, 178}, {1557, 216}, {1891, 125}}));

        lista.adicionar(new ItemCatalogo("Vento", Categoria.PODER,
            "sprites/Vento.png", 294, 177, new int[][] {
            {21, 181}, {251, 181}, {485, 176},
            {716, 180}, {940, 180}, {1168, 187}}));

        lista.adicionar(new ItemCatalogo("Escudo", Categoria.PODER,
            "sprites/Escudo.png", 305, 153, new int[][] {
            {221, 83}, {379, 108}, {538, 134}, {700, 148},
            {879, 127}, {1070, 91}, {1256, 79}}));

        // Armas: imagem parada, ou seja, um unico frame
        lista.adicionar(new ItemCatalogo("Espada", Categoria.ARMA,
            "sprites/espada.png", 193, 395, new int[][] {{521, 378}}));

        lista.adicionar(new ItemCatalogo("Arco e Flecha", Categoria.ARMA,
            "sprites/arcoFlecha.png", 116, 513, new int[][] {{383, 571}}));

        lista.adicionar(new ItemCatalogo("Machado", Categoria.ARMA,
            "sprites/machado.png", 174, 414, new int[][] {{451, 459}}));

        lista.adicionar(new ItemCatalogo("Lança", Categoria.ARMA,
            "sprites/lanca.png", 86, 590, new int[][] {{421, 561}}));

        return lista;
    }

    // ===== Comparacao e busca de texto, feitas manualmente =====

    private static final String COM_ACENTO = "áàâãäéèêëíìîïóòôõöúùûüç";
    private static final String SEM_ACENTO = "aaaaaeeeeiiiiooooouuuuc";

    private static char normalizar(char c) {
        c = Character.toLowerCase(c);

        for (int i = 0; i < COM_ACENTO.length(); i++) {
            if (COM_ACENTO.charAt(i) == c) {
                return SEM_ACENTO.charAt(i);
            }
        }

        return c;
    }

    /** Negativo se a vem antes de b, positivo se vem depois, zero se iguais. */
    public static int comparar(String a, String b) {
        int menor = a.length() < b.length() ? a.length() : b.length();

        for (int i = 0; i < menor; i++) {
            int diferenca = normalizar(a.charAt(i)) - normalizar(b.charAt(i));

            if (diferenca != 0) {
                return diferenca;
            }
        }

        return a.length() - b.length();
    }

    /** Verifica se o termo aparece em qualquer posicao do nome. */
    public static boolean contem(String nome, String termo) {
        for (int inicio = 0; inicio + termo.length() <= nome.length(); inicio++) {
            int i = 0;

            while (i < termo.length()
                && normalizar(nome.charAt(inicio + i)) == normalizar(termo.charAt(i))) {
                i++;
            }

            if (i == termo.length()) {
                return true;
            }
        }

        return false;
    }

    // ===== Classes internas =====

    /** Um poder ou uma arma do catalogo. */
    static class ItemCatalogo {

        public enum Categoria { PODER, ARMA }

        private final String nome;
        private final Categoria categoria;

        // Sprite sheet (pode ser null quando o item ainda nao tem imagem)
        private final String arquivo;
        private final int y;
        private final int altura;
        private final int[][] frames; // cada frame: {x, largura}

        public ItemCatalogo(String nome, Categoria categoria) {
            this(nome, categoria, null, 0, 0, null);
        }

        public ItemCatalogo(String nome, Categoria categoria, String arquivo,
                            int y, int altura, int[][] frames) {
            this.nome = nome;
            this.categoria = categoria;
            this.arquivo = arquivo;
            this.y = y;
            this.altura = altura;
            this.frames = frames;
        }

        public String getNome() { return nome; }
        public Categoria getCategoria() { return categoria; }
        public String getArquivo() { return arquivo; }
        public int getY() { return y; }
        public int getAltura() { return altura; }
        public int[][] getFrames() { return frames; }
    }

    /** Lista simplesmente encadeada, feita manualmente. */
    static class ListaEncadeada {

        public static class No {
            private final ItemCatalogo item;
            private No proximo;

            private No(ItemCatalogo item) {
                this.item = item;
            }

            public ItemCatalogo getItem() { return item; }
            public No getProximo() { return proximo; }
        }

        private No inicio;
        private No fim;
        private int tamanho;

        public No getInicio() { return inicio; }
        public int getTamanho() { return tamanho; }
        public boolean estaVazia() { return inicio == null; }

        /** Insere no final da lista. */
        public void adicionar(ItemCatalogo item) {
            No novo = new No(item);

            if (inicio == null) {
                inicio = novo;
            } else {
                fim.proximo = novo;
            }

            fim = novo;
            tamanho++;
        }

        /** Insertion sort por nome (A-Z), religando os proprios nos. */
        public void ordenarPorNome() {
            No ordenada = null;
            No atual = inicio;

            while (atual != null) {
                No seguinte = atual.proximo;

                if (ordenada == null
                    || comparar(atual.item.getNome(), ordenada.item.getNome()) < 0) {
                    atual.proximo = ordenada;
                    ordenada = atual;
                } else {
                    No anterior = ordenada;

                    while (anterior.proximo != null
                        && comparar(anterior.proximo.item.getNome(),
                        atual.item.getNome()) <= 0) {
                        anterior = anterior.proximo;
                    }

                    atual.proximo = anterior.proximo;
                    anterior.proximo = atual;
                }

                atual = seguinte;
            }

            inicio = ordenada;
            fim = ordenada;

            while (fim != null && fim.proximo != null) {
                fim = fim.proximo;
            }
        }

        /**
         * Busca linear: devolve uma NOVA lista com os itens da categoria cujo nome
         * contem o termo. Categoria null significa "todos".
         */
        public ListaEncadeada buscar(String termo, ItemCatalogo.Categoria categoria) {
            ListaEncadeada resultado = new ListaEncadeada();

            for (No no = inicio; no != null; no = no.proximo) {
                boolean categoriaOk =
                    categoria == null || no.item.getCategoria() == categoria;

                if (categoriaOk && contem(no.item.getNome(), termo)) {
                    resultado.adicionar(no.item);
                }
            }

            return resultado;
        }
    }

    /** Desenha a animacao de um poder, mantendo a proporcao de cada frame. */
    static class IconeAnimado extends Widget {

        private static final float DURACAO_FRAME = 0.12f;

        private final TextureRegion[] frames;
        private float tempo;
        private int maiorLado;

        public IconeAnimado(TextureRegion[] frames) {
            this.frames = frames;

            for (TextureRegion frame : frames) {
                maiorLado = Math.max(maiorLado, frame.getRegionWidth());
                maiorLado = Math.max(maiorLado, frame.getRegionHeight());
            }
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            tempo += delta;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            validate();

            TextureRegion frame = frames[(int) (tempo / DURACAO_FRAME) % frames.length];

            float escala = Math.min(getWidth(), getHeight()) / maiorLado;
            float largura = frame.getRegionWidth() * escala;
            float altura = frame.getRegionHeight() * escala;

            Color cor = getColor();
            batch.setColor(cor.r, cor.g, cor.b, cor.a * parentAlpha);
            batch.draw(frame,
                getX() + (getWidth() - largura) / 2,
                getY() + (getHeight() - altura) / 2,
                largura, altura);
        }
    }
}
