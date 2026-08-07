package servicio;

import estructuras.ArbolLibros;
import estructuras.ArbolUsuarios;
import estructuras.GrafoUsuarios;
import estructuras.GrafoLibros;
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
    private final GrafoUsuarios grafoUsuarios = new GrafoUsuarios();
    private final GrafoLibros grafoLibros = new GrafoLibros();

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

    // ==================== GRAFO DE USUARIOS ====================

    public String agregarUsuarioAlGrafo(String documento) {
        Usuario usuario = buscarUsuario(documento);
        if (usuario == null) {
            return "Error: no existe un usuario con el documento " + documento + ".";
        }
        if (grafoUsuarios.existeUsuario(documento)) {
            return "Error: el usuario " + documento + " ya está en el grafo.";
        }
        grafoUsuarios.agregarUsuario(usuario);
        historial.apilar("Se agregó al grafo al usuario " + usuario.getNombre() + " (" + documento + ").");
        return "Usuario " + usuario.getNombre() + " agregado al grafo correctamente.";
    }

    public String eliminarUsuarioDelGrafo(String documento) {
        if (!grafoUsuarios.existeUsuario(documento)) {
            return "Error: el usuario " + documento + " no está en el grafo.";
        }
        Usuario usuario = grafoUsuarios.buscarUsuario(documento);
        grafoUsuarios.eliminarUsuario(documento);
        historial.apilar("Se eliminó del grafo al usuario " + usuario.getNombre() + " (" + documento + ").");
        return "Usuario " + documento + " eliminado del grafo (incluidas sus relaciones).";
    }

    public String agregarRelacionEntreUsuarios(String docA, String docB, int peso) {
        if (!grafoUsuarios.existeUsuario(docA)) {
            return "Error: el usuario " + docA + " no está en el grafo.";
        }
        if (!grafoUsuarios.existeUsuario(docB)) {
            return "Error: el usuario " + docB + " no está en el grafo.";
        }
        if (peso <= 0) {
            return "Error: el peso debe ser un entero positivo.";
        }
        if (docA.equalsIgnoreCase(docB)) {
            return "Error: un usuario no puede relacionarse consigo mismo.";
        }
        grafoUsuarios.agregarRelacion(docA, docB, peso);
        historial.apilar("Relación creada en el grafo: " + docA + " ↔ " + docB + " (peso " + peso + ").");
        return "Relación registrada entre " + docA + " y " + docB + " con peso " + peso + ".";
    }

    public String eliminarRelacionEntreUsuarios(String docA, String docB) {
        if (!grafoUsuarios.tieneRelacion(docA, docB)) {
            return "Error: no existe relación entre " + docA + " y " + docB + ".";
        }
        grafoUsuarios.eliminarRelacion(docA, docB);
        historial.apilar("Relación eliminada del grafo: " + docA + " ↔ " + docB + ".");
        return "Relación eliminada entre " + docA + " y " + docB + ".";
    }

    public Usuario buscarUsuarioEnGrafo(String documento) {
        return grafoUsuarios.buscarUsuario(documento);
    }

    public ListaEnlazada<String> obtenerVecinosUsuario(String documento) {
        return grafoUsuarios.obtenerVecinos(documento);
    }

    public ListaEnlazada<String> recorridoBFSUsuarios(String documentoInicio) {
        return grafoUsuarios.recorridoBFS(documentoInicio);
    }

    public ListaEnlazada<String> recorridoDFSUsuarios(String documentoInicio) {
        return grafoUsuarios.recorridoDFS(documentoInicio);
    }

    public ListaEnlazada<String> caminoMinimoEntreUsuarios(String origen, String destino) {
        return grafoUsuarios.caminoMinimo(origen, destino);
    }

    public void mostrarGrafoUsuarios() {
        System.out.println("  Usuarios en el grafo: " + grafoUsuarios.cantidadUsuarios()
                + " | Relaciones: " + grafoUsuarios.cantidadRelaciones());
        grafoUsuarios.mostrarGrafo();
    }

    /**
     * Conecta en el grafo a los usuarios que tienen un préstamo activo del mismo libro.
     * El peso inicial es 1; si ya estaban conectados, incrementa el peso en 1.
     */
    public String conectarUsuariosPorLibroPrestado(String isbn) {
        ListaEnlazada<String> documentos = new ListaEnlazada<>();
        prestamosActivos.recorrer(p -> {
            if (p.getIsbnLibro().equalsIgnoreCase(isbn)) {
                if (!documentos.existe(d -> d.equalsIgnoreCase(p.getDocumentoUsuario()))) {
                    documentos.agregar(p.getDocumentoUsuario());
                }
            }
        });

        if (documentos.tamanio() < 2) {
            return "No hay suficientes usuarios con préstamo activo del ISBN " + isbn
                    + " para crear relaciones (se necesitan al menos 2).";
        }

        int relacionesCreadas = 0;
        for (int i = 0; i < documentos.tamanio(); i++) {
            for (int j = i + 1; j < documentos.tamanio(); j++) {
                String docA = documentos.obtener(i);
                String docB = documentos.obtener(j);

                if (!grafoUsuarios.existeUsuario(docA)) {
                    Usuario uA = buscarUsuario(docA);
                    if (uA != null) {
                        grafoUsuarios.agregarUsuario(uA);
                    }
                }
                if (!grafoUsuarios.existeUsuario(docB)) {
                    Usuario uB = buscarUsuario(docB);
                    if (uB != null) {
                        grafoUsuarios.agregarUsuario(uB);
                    }
                }

                int peso = 1;
                if (grafoUsuarios.tieneRelacion(docA, docB)) {
                    peso = grafoUsuarios.obtenerPesoRelacion(docA, docB) + 1;
                }
                if (grafoUsuarios.agregarRelacion(docA, docB, peso)) {
                    relacionesCreadas++;
                }
            }
        }

        historial.apilar("Conexión por libro " + isbn + ": " + relacionesCreadas + " relación(es) en el grafo.");
        return "Se procesaron " + relacionesCreadas + " relación(es) entre usuarios del ISBN " + isbn + ".";
    }

    public GrafoUsuarios getGrafoUsuarios() {
        return grafoUsuarios;
    }

    // ==================== GRAFO DE LIBROS ====================

    public String agregarLibroAlGrafo(String isbn) {
        Libro libro = buscarLibroPorIsbn(isbn);
        if (libro == null) {
            return "Error: no existe un libro con el ISBN " + isbn + ".";
        }
        if (grafoLibros.existeLibro(isbn)) {
            return "Error: el libro " + isbn + " ya está en el grafo.";
        }
        grafoLibros.agregarLibro(libro);
        historial.apilar("Se agregó al grafo el libro " + libro.getTitulo() + " (" + isbn + ").");
        return "Libro " + libro.getTitulo() + " agregado al grafo correctamente.";
    }

    public String eliminarLibroDelGrafo(String isbn) {
        if (!grafoLibros.existeLibro(isbn)) {
            return "Error: el libro " + isbn + " no está en el grafo.";
        }
        Libro libro = grafoLibros.buscarLibro(isbn);
        grafoLibros.eliminarLibro(isbn);
        historial.apilar("Se eliminó del grafo el libro " + libro.getTitulo() + " (" + isbn + ").");
        return "Libro " + isbn + " eliminado del grafo (incluidas sus relaciones).";
    }

    public String agregarRelacionEntreLibros(String isbnA, String isbnB, int peso) {
        if (!grafoLibros.existeLibro(isbnA)) {
            return "Error: el libro " + isbnA + " no está en el grafo.";
        }
        if (!grafoLibros.existeLibro(isbnB)) {
            return "Error: el libro " + isbnB + " no está en el grafo.";
        }
        if (peso <= 0) {
            return "Error: el peso debe ser un entero positivo.";
        }
        if (isbnA.equalsIgnoreCase(isbnB)) {
            return "Error: un libro no puede relacionarse consigo mismo.";
        }
        grafoLibros.agregarRelacion(isbnA, isbnB, peso);
        historial.apilar("Relación creada en el grafo: " + isbnA + " ↔ " + isbnB + " (peso " + peso + ").");
        return "Relación registrada entre " + isbnA + " y " + isbnB + " con peso " + peso + ".";
    }

    public String eliminarRelacionEntreLibros(String isbnA, String isbnB) {
        if (!grafoLibros.tieneRelacion(isbnA, isbnB)) {
            return "Error: no existe relación entre " + isbnA + " y " + isbnB + ".";
        }
        grafoLibros.eliminarRelacion(isbnA, isbnB);
        historial.apilar("Relación eliminada del grafo: " + isbnA + " ↔ " + isbnB + ".");
        return "Relación eliminada entre " + isbnA + " y " + isbnB + ".";
    }

    public Libro buscarLibroEnGrafo(String isbn) {
        return grafoLibros.buscarLibro(isbn);
    }

    public ListaEnlazada<String> obtenerVecinosLibro(String isbn) {
        return grafoLibros.obtenerVecinos(isbn);
    }

    public ListaEnlazada<String> recorridoBFSLibros(String isbnInicio) {
        return grafoLibros.recorridoBFS(isbnInicio);
    }

    public ListaEnlazada<String> recorridoDFSLibros(String isbnInicio) {
        return grafoLibros.recorridoDFS(isbnInicio);
    }

    public ListaEnlazada<String> caminoMinimoEntreLibros(String origen, String destino) {
        return grafoLibros.caminoMinimo(origen, destino);
    }

    public void mostrarGrafoLibros() {
        System.out.println("  Libros en el grafo: " + grafoLibros.cantidadLibros()
                + " | Relaciones: " + grafoLibros.cantidadRelaciones());
        grafoLibros.mostrarGrafo();
    }

    public GrafoLibros getGrafoLibros() {
        return grafoLibros;
    }
}
