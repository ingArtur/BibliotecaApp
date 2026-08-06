package modelo;

public class Libro {

    private final String isbn;
    private String titulo;
    private String autor;
    private int ejemplaresTotales;
    private int ejemplaresDisponibles;

    public Libro(String isbn, String titulo, String autor, int ejemplares) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.ejemplaresTotales = ejemplares;
        this.ejemplaresDisponibles = ejemplares;
    }

    public boolean hayDisponibles() {return ejemplaresDisponibles > 0; }

    public void prestarUno() {
        if (ejemplaresDisponibles > 0) {
            ejemplaresDisponibles--;
        }
    }

    public void devolverUno() {
        if (ejemplaresDisponibles < ejemplaresTotales) {
            ejemplaresDisponibles++;
        }
    }
    public String getIsbn() {
        return isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getEjemplaresTotales() {
        return ejemplaresTotales;
    }

    public int getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }

    @Override
    public String toString() {
        return String.format("[%s] \"%s\" - %s | Disponibles: %d/%d", isbn, titulo, autor, ejemplaresDisponibles, ejemplaresTotales);
    }
}




