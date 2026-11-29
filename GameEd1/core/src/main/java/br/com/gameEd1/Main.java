package br.com.gameEd1;

import com.badlogic.gdx.Game;
import br.com.gameEd1.MenuScreen;

import java.io.IOException;

/** Essa main ela serve para inicializar o game e controlar as telas*/
public class Main extends Game {

    public static final int CAPACIDADE_INVENTARIO = 3;

    // inventario do jogador, está aqui caso tivesse outras fases n ia perder os itens por criar um novo inventario
    private final Inventario<Poder> inventario = new Inventario<>(CAPACIDADE_INVENTARIO);

    private final GerenciadorSave gerenciadorSave = new GerenciadorSave();

    // ---------- SESSÃO: o save que está em uso ----------
    private int slotAtual = 0;                      // 0 = nenhum save em uso
    private boolean bauCasaMagoColetado = false;

    public Inventario<Poder> getInventario() {
        return inventario;
    }

    public GerenciadorSave getGerenciadorSave() {
        return gerenciadorSave;
    }

    public int getSlotAtual() {
        return slotAtual;
    }

    public boolean isBauCasaMagoColetado() {
        return bauCasaMagoColetado;
    }

    public void setBauCasaMagoColetado(boolean coletado) {
        this.bauCasaMagoColetado = coletado;
    }

    /** Começa um jogo zerado no slot e já cria o arquivo de save. */
    public void novoJogo(int slot) throws IOException {
        inventario.esvaziar();
        bauCasaMagoColetado = false;
        gravar(slot);
        slotAtual = slot;
    }

    /** Lê o save do slot e aplica no jogo. Se o arquivo for inválido, não muda nada. */
    public void carregarJogo(int slot) throws IOException {
        DadosDoSave dados = gerenciadorSave.carregar(slot);

        if (dados.poderes.length > inventario.capacidade()) {
            throw new IOException("save tem poderes demais para o inventário");
        }

        inventario.esvaziar();
        for (Poder poder : dados.poderes) {
            inventario.empilhar(poder);
        }
        bauCasaMagoColetado = dados.bauCasaMagoColetado;
        slotAtual = slot;
    }

    /** Grava o estado atual no slot em uso. */
    public void salvarJogo() throws IOException {
        if (slotAtual == 0) {
            throw new IllegalStateException("nenhum slot em uso");
        }
        gravar(slotAtual);
    }

    // monta o DadosDoSave com o estado atual e grava no slot
    private void gravar(int slot) throws IOException {
        DadosDoSave dados = new DadosDoSave();
        dados.bauCasaMagoColetado = bauCasaMagoColetado;

        dados.poderes = new Poder[inventario.tamanho()];
        for (int i = 0; i < dados.poderes.length; i++) {
            dados.poderes[i] = inventario.obter(i);   // da base ao topo
        }

        gerenciadorSave.salvar(slot, dados);
    }

    /* inventario do jogador, está aqui caso tivesse outras fases n ia perder os itens por criar um novo inventario
    private final Inventario<Poder> inventario = new Inventario<>(3);

    public Inventario<Poder> getInventario() {
        return inventario;
    } */

    @Override
    public void create() {
        // Inicializa o menu principal
        setScreen(new MenuScreen(this));
    }

    @Override
    public void dispose() {
        // Libera os recursos da tela atual
        super.dispose();
    }
}
