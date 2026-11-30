package br.com.gameEd1;

/**
 * As quatro armas do mago. Cada linha da folha "mago_armas.png" é uma arma:
 * 5 quadros "equipado" (colunas 0-4) + os quadros de ataque (a partir da coluna 5).
 *
 * Os números de hitbox estão em pixels do MUNDO, medidos a partir da borda da
 * hitbox do mago (para o lado em que ele olha). Mexa neles para ajustar o jogo.
 */
public enum Arma {

    //        nome       linha dano quadros tempo/quadro  golpeIni golpeFim  larg  alt  yBase empurrão recarga  àDistância
    ARCO   ("Arco",       0,   8,    5,      0.09f,         4,       4,       0,    0,    0,     0f,    0.35f,   true),
    ESPADA ("Espada",     1,  12,    6,      0.07f,         3,       5,      62,   70,    8,   260f,    0.15f,   false),
    LANCA  ("Lança",      2,  14,    6,      0.08f,         1,       4,      76,   22,   26,   200f,    0.20f,   false),
    MACHADO("Machado",    3,  24,    5,      0.12f,         2,       3,      66,   80,    0,   380f,    0.35f,   false);

    private final String nome;
    private final int linha;              // linha na folha de sprites
    private final int dano;
    private final int quadrosAtaque;
    private final float tempoPorQuadro;
    private final int quadroInicioGolpe;  // primeiro quadro em que o golpe machuca (arco: quadro em que a flecha sai)
    private final int quadroFimGolpe;     // último quadro em que o golpe machuca
    private final float largura, altura, yBase;   // hitbox do golpe (corpo a corpo)
    private final float empurrao;         // velocidade com que o inimigo é jogado para trás
    private final float recarga;          // espera entre um ataque e outro
    private final boolean aDistancia;

    Arma(String nome, int linha, int dano, int quadrosAtaque, float tempoPorQuadro,
         int quadroInicioGolpe, int quadroFimGolpe,
         float largura, float altura, float yBase,
         float empurrao, float recarga, boolean aDistancia) {

        this.nome = nome;
        this.linha = linha;
        this.dano = dano;
        this.quadrosAtaque = quadrosAtaque;
        this.tempoPorQuadro = tempoPorQuadro;
        this.quadroInicioGolpe = quadroInicioGolpe;
        this.quadroFimGolpe = quadroFimGolpe;
        this.largura = largura;
        this.altura = altura;
        this.yBase = yBase;
        this.empurrao = empurrao;
        this.recarga = recarga;
        this.aDistancia = aDistancia;
    }

    public float duracaoAtaque() { return quadrosAtaque * tempoPorQuadro; }

    public String getNome()              { return nome; }
    public int getLinha()                { return linha; }
    public int getDano()                 { return dano; }
    public int getQuadrosAtaque()        { return quadrosAtaque; }
    public float getTempoPorQuadro()     { return tempoPorQuadro; }
    public int getQuadroInicioGolpe()    { return quadroInicioGolpe; }
    public int getQuadroFimGolpe()       { return quadroFimGolpe; }
    public float getLargura()            { return largura; }
    public float getAltura()             { return altura; }
    public float getYBase()              { return yBase; }
    public float getEmpurrao()           { return empurrao; }
    public float getRecarga()            { return recarga; }
    public boolean isADistancia()        { return aDistancia; }
}
