package br.com.gameEd1;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

/**
 Matriz de colisão do mapa:
    0 = livre
    1 = sólido
 */
public class MapaColisao {

    public static final int LIVRE = 0;
    public static final int SOLIDO = 1;

    // Plataforma com menos tiles livres que isso entre ela e o chão não ganha colisão:
    // o mago tem 72 px (3 tiles) de altura, então ela fecharia a passagem no chão.
    // Use 0 para que TODAS as plataformas sejam sólidas.
    private static final int FOLGA_MINIMA_TILES = 3;

    private final int[][] grade;
    private final int colunas;
    private final int linhas;
    private final float tamTile;   // tamanho de 1 tile no mundo (16 * escala = 32)

    public MapaColisao(TiledMap mapa, float escala) {

        colunas = mapa.getProperties().get("width", Integer.class);
        linhas = mapa.getProperties().get("height", Integer.class);

        int tileLargura = mapa.getProperties().get("tilewidth", Integer.class);
        int tileAltura = mapa.getProperties().get("tileheight", Integer.class);

        tamTile = tileLargura * escala;

        grade = new int[linhas][colunas];   // começa tudo 0 (livre)

        preencherPelosObjetos(mapa, tileLargura, tileAltura);

        // plataformas (tábuas, cogumelos...): sólidaa
        // As móveis ficam paradas onde o mapa as desenha (n se move ainda)
        preencherPlataformas(mapa, "plataformas_one_way", tileLargura, tileAltura);
        preencherPlataformas(mapa, "plataformas_moveis", tileLargura, tileAltura);
    }

    // Lê a camada de objetos "colisoes" do Tiled e marca 1 em cada tile coberto
    private void preencherPelosObjetos(TiledMap mapa, int tw, int th) {

        MapLayer camada = mapa.getLayers().get("colisoes");

        if (camada == null) {
            throw new IllegalStateException("O mapa não tem a camada 'colisoes'");
        }

        for (MapObject obj : camada.getObjects()) {

            if (!(obj instanceof RectangleMapObject)) continue;

            // O libGDX já entrega o retângulo com Y para CIMA, em pixels do Tiled
            Rectangle r = ((RectangleMapObject) obj).getRectangle();

            int colIni = (int) Math.floor(r.x / tw);
            int colFim = (int) Math.ceil((r.x + r.width) / tw) - 1;

            int baixoIni = (int) Math.floor(r.y / th);                // contado de baixo
            int baixoFim = (int) Math.ceil((r.y + r.height) / th) - 1;

            for (int b = baixoIni; b <= baixoFim; b++) {

                int linha = linhas - 1 - b;   // converte "de baixo" para "de cima"

                for (int c = colIni; c <= colFim; c++) {

                    if (linha >= 0 && linha < linhas && c >= 0 && c < colunas) {
                        grade[linha][c] = SOLIDO;
                    }
                }
            }
        }
    }

    // Lê um grupo de plataformas do Tiled e marca 1 nos tiles de cada uma
    // (mesma conversão do grupo "colisoes"). Se o mapa não tem o grupo, não faz nada.
    // Percorre todas as camadas com esse nome porque o mapa tem uma camada de tiles e
    // um grupo de objetos chamados "plataformas_moveis" (só o grupo tem objetos).
    private void preencherPlataformas(TiledMap mapa, String nomeCamada, int tw, int th) {

        for (MapLayer camada : mapa.getLayers()) {

            if (!nomeCamada.equals(camada.getName())) continue;

            for (MapObject obj : camada.getObjects()) {

                if (!(obj instanceof RectangleMapObject)) continue;

                Rectangle r = ((RectangleMapObject) obj).getRectangle();

                int colIni = (int) Math.floor(r.x / tw);
                int colFim = (int) Math.ceil((r.x + r.width) / tw) - 1;

                int baixoIni = (int) Math.floor(r.y / th);                // contado de baixo
                int baixoFim = (int) Math.ceil((r.y + r.height) / th) - 1;

                // baixa demais para o mago passar por baixo: fica sem colisão
                if (!temFolgaParaPassar(colIni, colFim, baixoIni)) continue;

                for (int b = baixoIni; b <= baixoFim; b++) {

                    int linha = linhas - 1 - b;   // converte "de baixo" para "de cima"

                    for (int c = colIni; c <= colFim; c++) {

                        if (linha >= 0 && linha < linhas && c >= 0 && c < colunas) {
                            grade[linha][c] = SOLIDO;
                        }
                    }
                }
            }
        }
    }

    // O mago consegue passar por baixo da plataforma (em todas as colunas dela)?
    private boolean temFolgaParaPassar(int colIni, int colFim, int baixo) {

        for (int c = colIni; c <= colFim; c++) {

            if (c < 0 || c >= colunas) continue;

            int livres = tilesLivresAbaixo(c, baixo);

            // -1 = não há chão embaixo (buraco): não atrapalha o caminho
            if (livres >= 0 && livres < FOLGA_MINIMA_TILES) {
                return false;
            }
        }
        return true;
    }

    // Quantos tiles livres existem abaixo de "baixo" até o próximo sólido (-1 = nenhum)
    private int tilesLivresAbaixo(int coluna, int baixo) {

        int livres = 0;

        for (int b = baixo - 1; b >= 0; b--) {

            int linha = linhas - 1 - b;

            if (linha >= 0 && linha < linhas && grade[linha][coluna] == SOLIDO) {
                return livres;
            }
            livres++;
        }
        return -1;
    }

    // Consulta direta na matriz (linha 0 = topo)
    public int get(int linha, int coluna) {
        return grade[linha][coluna];
    }

    // Consulta por tile contado DE BAIXO (mais natural na física, onde Y sobe)
    private boolean solido(int coluna, int linhaDeBaixo) {

        if (coluna < 0 || coluna >= colunas) return true;     // bordas laterais = parede
        if (linhaDeBaixo < 0) return true;                    // abaixo do mapa = chão
        if (linhaDeBaixo >= linhas) return false;             // acima do mapa = livre

        return grade[linhas - 1 - linhaDeBaixo][coluna] == SOLIDO;
    }

    // A caixa (x, y, largura, altura) em coordenadas do mundo encosta em algo sólido?
    public boolean colide(float x, float y, float largura, float altura) {

        int c0 = (int) Math.floor(x / tamTile);
        int c1 = (int) Math.floor((x + largura - 0.01f) / tamTile);
        int b0 = (int) Math.floor(y / tamTile);
        int b1 = (int) Math.floor((y + altura - 0.01f) / tamTile);

        for (int b = b0; b <= b1; b++) {
            for (int c = c0; c <= c1; c++) {
                if (solido(c, b)) return true;
            }
        }
        return false;
    }

    public float getTamTile() { return tamTile; }
    public int getColunas() { return colunas; }
    public int getLinhas() { return linhas; }

    // Para mostrar ao professor / depurar: imprime um trecho da matriz no console
    public void imprimir(int colIni, int colFim) {

        for (int l = 0; l < linhas; l++) {

            StringBuilder sb = new StringBuilder();

            for (int c = colIni; c < colFim && c < colunas; c++) {
                sb.append(grade[l][c]).append(' ');
            }
            System.out.println(sb);
        }
    }
}
