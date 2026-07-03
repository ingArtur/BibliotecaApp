package servicio;

import estructuras.ArbolLibros;
import estructuras.ArbolUsuarios;
import modelo.Libro;
import estructuras.Cola;
import estructuras.ListaEnlazada;
import estructuras.Pila;
import modelo.Prestamo;
import modelo.Usuario;


public class Biblioteca {


    private static final int MAX_PRESTAMOS_POR_USUARIO = 3;

    private final ListaEnlazada<Libro> catalogo;
    private final ListaEnlazada<Usuario> usuarios;
    private final ListaEnlazada<Prestamo> prestamosActivos;
    private final Pila<String> historial;
    private final ArbolLibros librosPorIsbn = new ArbolLibros();
    private final ArbolUsuarios usuariosPorDocumento = new ArbolUsuarios();

    private final ListaEnlazada<ReservaLibro> reservas;


    private static class ReservaLibro {
        final String isbn;
        final Cola<String> colaEspera;

        ReservaLibro(String isbn) {
            this.isbn = isbn;
            this.colaEspera = new Cola<>();
        }
    }


    public Biblioteca() {
        this.catalogo = new ListaEnlazada<>();
        this.usuarios = new ListaEnlazada<>();
        this.prestamosActivos = new ListaEnlazada<>();
        this.historial = new Pila<>();
        this.reservas = new ListaEnlazada<>();
    }

    // ==================== GESTIÓN DE LIBROS ====================


    public String registrarLibro(String isbn, String titulo, String autor, int ejemplares) {
        if (isbn == null || isbn.isBlank()) {
            return "Error: el ISBN no puede estar vacío.";
        }
        if (catalogo.existe(l -> l.getIsbn().equalsIgnoreCase(isbn))) {
            return "Error: ya existe un libro con el ISBN " + isbn + ".";
        }
        if (ejemplares <= 0) {
            return "Error: la cantidad de ejemplares debe ser mayor a cero.";
        }
        catalogo.agregar(new Libro(isbn, titulo, autor, ejemplares));
        historial.apilar("Se registró el libro \"" + titulo + "\" (" + isbn + ").");
        return "Libro \"" + titulo + "\" registrado correctamente.";
    }

    public Libro buscarLibroPorIsbn(String isbn) {
        return catalogo.buscar(l -> l.getIsbn().equalsIgnoreCase(isbn));
    }


    public ListaEnlazada<Libro> buscarLibrosPorTitulo(String texto) {
        ListaEnlazada<Libro> resultados = new ListaEnlazada<>();
        String objetivo = texto.toLowerCase();
        catalogo.recorrer(libro -> {
            if (libro.getTitulo().toLowerCase().contains(objetivo)) {
                resultados.agregar(libro);
            }
        });
        return resultados;
    }

    public ListaEnlazada<Libro> getCatalogo() {
        return catalogo;
    }

    // ==================== GESTIÓN DE USUARIOS ====================


    public String registrarUsuario(String documento, String nombre, String correo) {
        if (documento == null || documento.isBlank()) {
            return "Error: el documento no puede estar vacío.";
        }
        if (usuarios.existe(u -> u.getDocumento().equalsIgnoreCase(documento))) {
            return "Error: ya existe un usuario con el documento " + documento + ".";
        }
        usuarios.agregar(new Usuario(documento, nombre, correo));
        historial.apilar("Se registró el usuario " + nombre + " (" + documento + ").");
        return "Usuario " + nombre + " registrado correctamente.";
    }


    public Usuario buscarUsuario(String documento) {
        return usuarios.buscar(u -> u.getDocumento().equalsIgnoreCase(documento));
    }


    public ListaEnlazada<Usuario> getUsuarios() {
        return usuarios;
    }

    // ==================== PRÉSTAMOS Y DEVOLUCIONES ====================

    public String prestarLibro(String isbn, String documento) {
        Libro libro = buscarLibroPorIsbn(isbn);
        if (libro == null) {
            return "Error: no existe un libro con el ISBN " + isbn + ".";
        }
        Usuario usuario = buscarUsuario(documento);
        if (usuario == null) {
            return "Error: no existe un usuario con el documento " + documento + ".";
        }
        if (usuario.getLibrosPrestados() >= MAX_PRESTAMOS_POR_USUARIO) {
            return "Error: " + usuario.getNombre() + " ya alcanzó el límite de "
                    + MAX_PRESTAMOS_POR_USUARIO + " préstamos.";
        }

        if (!libro.hayDisponibles()) {
            encolarReserva(isbn, documento);
            return "Sin ejemplares disponibles. " + usuario.getNombre()
                    + " quedó en lista de espera para \"" + libro.getTitulo() + "\".";
        }


        libro.prestarUno();
        usuario.registrarPrestamo();
        prestamosActivos.agregar(new Prestamo(
                libro.getIsbn(), libro.getTitulo(),
                usuario.getDocumento(), usuario.getNombre()));
        historial.apilar("Préstamo: \"" + libro.getTitulo() + "\" a " + usuario.getNombre() + ".");
        return "Préstamo realizado: \"" + libro.getTitulo() + "\" → " + usuario.getNombre() + ".";
    }


    public String devolverLibro(String isbn, String documento) {
        Prestamo prestamo = prestamosActivos.buscar(p ->
                p.getIsbnLibro().equalsIgnoreCase(isbn)
                        && p.getDocumentoUsuario().equalsIgnoreCase(documento));
        if (prestamo == null) {
            return "Error: no se encontró un préstamo activo de ese libro para ese usuario.";
        }

        Libro libro = buscarLibroPorIsbn(isbn);
        Usuario usuario = buscarUsuario(documento);

        // Se elimina el préstamo de los activos y se actualizan contadores
        prestamosActivos.eliminarSi(p ->
                p.getIsbnLibro().equalsIgnoreCase(isbn)
                        && p.getDocumentoUsuario().equalsIgnoreCase(documento));
        libro.devolverUno();
        usuario.registrarDevolucion();
        historial.apilar("Devolución: \"" + libro.getTitulo() + "\" de " + usuario.getNombre() + ".");

        String mensaje = "Devolución registrada: \"" + libro.getTitulo() + "\".";

        // Si alguien esperaba en la cola de reservas, se le asigna el ejemplar
        String docEnEspera = desencolarReserva(isbn);
        if (docEnEspera != null) {
            String resultadoAuto = prestarLibro(isbn, docEnEspera);
            mensaje += "\n  → Reserva atendida automáticamente: " + resultadoAuto;
        }
        return mensaje;
    }


    public ListaEnlazada<Prestamo> getPrestamosActivos() {
        return prestamosActivos;
    }

    // ==================== RESERVAS (COLAS FIFO) ====================

    private void encolarReserva(String isbn, String documento) {
        ReservaLibro entrada = reservas.buscar(r -> r.isbn.equalsIgnoreCase(isbn));
        if (entrada == null) {
            entrada = new ReservaLibro(isbn);
            reservas.agregar(entrada);
        }
        entrada.colaEspera.encolar(documento);
    }


    private String desencolarReserva(String isbn) {
        ReservaLibro entrada = reservas.buscar(r -> r.isbn.equalsIgnoreCase(isbn));
        if (entrada == null || entrada.colaEspera.estaVacia()) {
            return null;
        }
        return entrada.colaEspera.desencolar();
    }


    public int reservasPendientes(String isbn) {
        ReservaLibro entrada = reservas.buscar(r -> r.isbn.equalsIgnoreCase(isbn));
        return entrada == null ? 0 : entrada.colaEspera.tamanio();
    }

    // ==================== HISTORIAL (PILA LIFO) ====================


    public Pila<String> getHistorial() {
        return historial;
    }


    public String ultimaAccion() {
        if (historial.estaVacia()) {
            return "No hay acciones registradas todavía.";
        }
        return historial.cima();
    }
    public void registrarLibroEnArbol(Libro libro) {
        librosPorIsbn.insertar(libro);
    }

    public Libro buscarLibroEnArbol(String isbn) {
        return librosPorIsbn.buscar(isbn);
    }

    public void listarLibrosOrdenadosPorIsbn() {
        librosPorIsbn.recorridoInOrden();
    }

    public void eliminarLibroDelArbol(String isbn) {
        librosPorIsbn.eliminar(isbn);
    }

    public void registrarUsuarioEnArbol(Usuario usuario) {
        usuariosPorDocumento.insertar(usuario);
    }

    public Usuario buscarUsuarioEnArbol(String documento) {
        return usuariosPorDocumento.buscar(documento);
    }

    public void listarUsuariosOrdenadosPorDocumento() {
        usuariosPorDocumento.recorridoInOrden();
    }

    public void eliminarUsuarioDelArbol(String documento) {
        usuariosPorDocumento.eliminar(documento);
    }

}
