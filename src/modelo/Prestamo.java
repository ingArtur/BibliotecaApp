package modelo;

public class Prestamo {


    private final String isbnLibro;
    private final String documentoUsuario;
    private final String tituloLibro;
    private final String nombreUsuario;

    public  Prestamo(String isbnLibro, String tituloLibro,
                     String documentoUsuario, String nombreUsuario) {
        this.isbnLibro = isbnLibro;
        this.tituloLibro = tituloLibro;
        this.documentoUsuario = documentoUsuario;
        this.nombreUsuario = nombreUsuario;
    }

    public String getIsbnLibro() {
        return isbnLibro;
    }

    public String getDocumentoUsuario() {
        return documentoUsuario;
    }

    public String getTituloLibro() {
        return tituloLibro;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    @Override
    public  String toString() {
        return String.format("\"%s\" (%s) → %s (%s)",
                tituloLibro, isbnLibro, nombreUsuario, documentoUsuario);
    }
}
