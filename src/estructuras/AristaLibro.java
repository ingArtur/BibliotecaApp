package estructuras;

/**
 * Representa una arista en el grafo de libros hacia un libro vecino.
 * El peso indica la fuerza de la relación entre libros (género, temática, préstamos compartidos, etc.).
 */
public class AristaLibro {
    final String isbnDestino;
    int peso;

    public AristaLibro(String isbnDestino, int peso) {
        this.isbnDestino = isbnDestino;
        this.peso = peso;
    }

    public String getIsbnDestino() {
        return isbnDestino;
    }

    public int getPeso() {
        return peso;
    }
}
