package br.com.gameEd1;

/** tudo o que é gravado no arquivo de save. */
public class DadosDoSave {

    public long salvoEm;                          // data/hora do salvamento (milissegundos)
    public boolean bauCasaMagoColetado = false;   // salvar se o bau foi coletado
    public Poder[] poderes = new Poder[0];        // da base ao topo da pilha
}
