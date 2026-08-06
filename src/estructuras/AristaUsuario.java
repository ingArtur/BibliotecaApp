package estructuras;

/**
 * Representa una arista en el grafo de usuarios hacia un usuario vecino.
 * El peso indica la fuerza de la relación (afinidad lectora, recomendaciones, etc.).
 */
public class AristaUsuario {
    final String documentoDestino;
    int peso;

    public AristaUsuario(String documentoDestino, int peso) {
        this.documentoDestino = documentoDestino;
        this.peso = peso;
    }

    public String getDocumentoDestino() {
        return documentoDestino;
    }

    public int getPeso() {
        return peso;
    }
}
