package modelo;

public class Usuario {



    private final String documento;
    private String nombre;
    private String correo;
    private int librosPrestados;

    public Usuario(String documento, String nombre, String correo) {
        this.documento = documento;
        this.nombre = nombre;
        this.correo = correo;
        this.librosPrestados = 0;
    }

    public  void registrarPrestamo() {librosPrestados++;}

    public void registrarDevolucion() {
        if (librosPrestados > 0) {
            librosPrestados--;
        }
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public int getLibrosPrestados() {
        return librosPrestados;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Préstamos activos: %d",
                documento, nombre, correo, librosPrestados);
    }
}
