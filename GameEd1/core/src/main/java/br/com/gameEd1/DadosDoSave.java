package br.com.gameEd1;

/** tudo o que é gravado no arquivo de save. */
public class DadosDoSave {

    public long salvoEm;                          // data/hora do salvamento (milissegundos)
    public boolean bauCasaMagoColetado = false;
    public Poder[] poderes = new Poder[0];        // da base ao topo da pilha
}
