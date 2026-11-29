package br.com.gameEd1;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Lê e grava os saves em arquivos binários (slots de 1 a TOTAL_SLOTS). */
public class GerenciadorSave {

    public static final int TOTAL_SLOTS = 3;

    private static final int ASSINATURA = 0x47454431;   // "GED1": identifica um save deste jogo
    private static final int VERSAO = 1;                // muda se o formato do arquivo mudar
    private static final int MAX_PODERES = 16;          // proteção contra arquivo corrompido

    private final File pasta;

    /** usa a pasta padrão do projeto no caso a .projetoJogoJava\saves */
    public GerenciadorSave() {
        this(new File("saves"));
    }

    /** usa outra pasta. */
    public GerenciadorSave(File pasta) {
        this.pasta = pasta;
    }

    private File arquivo(int slot) {
        if (slot < 1 || slot > TOTAL_SLOTS) {
            throw new IllegalArgumentException("slot deve ser de 1 a " + TOTAL_SLOTS);
        }
        return new File(pasta, "slot" + slot + ".sav");
    }

    public boolean existe(int slot) {
        return arquivo(slot).isFile();
    }

    public void salvar(int slot, DadosDoSave dados) throws IOException {
        pasta.mkdirs();

        File destino = arquivo(slot);
        File temporario = new File(pasta, "slot" + slot + ".tmp");

        try (DataOutputStream saida = new DataOutputStream(
            new BufferedOutputStream(new FileOutputStream(temporario)))) {

            saida.writeInt(ASSINATURA);
            saida.writeInt(VERSAO);
            saida.writeLong(System.currentTimeMillis());
            saida.writeBoolean(dados.bauCasaMagoColetado);
            saida.writeInt(dados.poderes.length);

            for (Poder poder : dados.poderes) {
                saida.writeUTF(poder.getTipo().name());   // grava o NOME, não a posição no enum
                saida.writeInt(poder.getCargas());
            }
        }

        // só troca o save antigo depois de gravar o novo por inteiro
        Files.move(temporario.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    // apaga o save do slot. Não faz nada se o slot já estiver vazio
    public void apagar(int slot) throws IOException {
        Files.deleteIfExists(arquivo(slot).toPath());
    }

    public DadosDoSave carregar(int slot) throws IOException {

        try (DataInputStream entrada = new DataInputStream(
            new BufferedInputStream(new FileInputStream(arquivo(slot))))) {

            if (entrada.readInt() != ASSINATURA) {
                throw new IOException("não é um save deste jogo");
            }

            int versao = entrada.readInt();
            if (versao != VERSAO) {
                throw new IOException("versão de save não suportada: " + versao);
            }

            DadosDoSave dados = new DadosDoSave();
            dados.salvoEm = entrada.readLong();
            dados.bauCasaMagoColetado = entrada.readBoolean();

            int quantidade = entrada.readInt();
            if (quantidade < 0 || quantidade > MAX_PODERES) {
                throw new IOException("quantidade de poderes inválida: " + quantidade);
            }

            dados.poderes = new Poder[quantidade];

            for (int i = 0; i < quantidade; i++) {
                Poder.Tipo tipo = Poder.Tipo.valueOf(entrada.readUTF());
                int cargas = entrada.readInt();
                dados.poderes[i] = new Poder(tipo, cargas);
            }

            return dados;

        } catch (IllegalArgumentException e) {
            // tipo de poder desconhecido ou cargas inválidas
            throw new IOException("save corrompido", e);
        }
    }

    /** pasta onde os saves ficam */
    public File getPasta() {
        return pasta;
    }
}
