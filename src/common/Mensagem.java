package common;

import java.io.Serializable;

public class Mensagem implements Serializable {

    private static final long serialVersionUID = 1L;

    public TipoRequisicao tipo;
    public int valor1;
    public int valor2;
    public int servidorID; // usado pelo balanceador na escrita

    public Mensagem(TipoRequisicao tipo) {
        this.tipo = tipo;
    }

    public Mensagem(TipoRequisicao tipo, int v1, int v2) {
        this.tipo = tipo;
        this.valor1 = v1;
        this.valor2 = v2;
    }
}