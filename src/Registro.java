public class Registro {
    final String dominio;
    final String tipo;
    final String valor;
    public Registro(String dominio, String tipo, String valor) {
        this.dominio = dominio;
        this.tipo = tipo;
        this.valor = valor;

    }

    public String getDominio() {
        return dominio;
    }

    public String getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return dominio + " " + tipo + " " + valor;
    }
}
