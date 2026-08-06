package ui;

import estructuras.ListaEnlazada;
import modelo.Libro;
import servicio.Biblioteca;

import java.util.Scanner;

public class MenuConsola {

    private final Biblioteca biblioteca;
    private final Scanner sc;

    public  MenuConsola() {
        this.biblioteca = new Biblioteca();
        this.sc = new Scanner(System.in);
    }

    public void iniciar() {
        cargarDatosDeEjemplo();
        mostrarBienvenida();

        boolean salir = false;
        while (!salir) {
            mostrarMenuPrincipal();
            int opcion = leerEntero("Seleccionar una opción");
            System.out.println();
            switch (opcion) {
                case 1 -> menuLibros();
                case 2 -> menuUsuarios();
                case 3 -> prestarLibro();
                case 4 -> devolverLibro();
                case 5 -> verPrestamosActivos();
                case 6 -> verHistorial();
                case 0 -> {
                    salir = true;
                    System.out.println("¡Gracias por usar el Sistema de Biblioteca! Hasta pronto.");
                }
                default -> System.out.println("Opción no valida. Intente de nuevo");
            }
            if (!salir) pausar();
        }
    }

    // ==================== MENÚS ====================

    private void mostrarBienvenida() {
        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║      SISTEMA DE GESTIÓN DE BIBLIOTECA           ║");
        System.out.println("║      Estructuras de Datos Lineales · Java       ║");
        System.out.println("╚════════════════════════════════════════════════╝");
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n┌──────────── MENÚ PRINCIPAL ────────────┐");
        System.out.println("│  1. Gestión de libros                   │");
        System.out.println("│  2. Gestión de usuarios                 │");
        System.out.println("│  3. Prestar un libro                    │");
        System.out.println("│  4. Devolver un libro                   │");
        System.out.println("│  5. Ver préstamos activos               │");
        System.out.println("│  6. Ver historial de acciones           │");
        System.out.println("│  0. Salir                               │");
        System.out.println("└─────────────────────────────────────────┘");
    }

    // ---------- Submenú de libros ----------

    private void menuLibros() {
        System.out.println("──── GESTIÓN DE LIBROS ────");
        System.out.println("  1. Registrar libro");
        System.out.println("  2. Listar catálogo");
        System.out.println("  3. Buscar por título");
        System.out.println("  4. Buscar por ISBN");
        int op = leerEntero("Opción: ");
        System.out.println();
        switch (op) {
            case 1 -> registrarLibro();
            case 2 -> listarCatalogo();
            case 3 -> buscarPorTitulo();
            case 4 -> buscarPorIsbn();
            default -> System.out.println(" Opción no válida.");
        }
    }

    private void registrarLibro() {
        System.out.println("» Registrar nuevo libro");
        String isbn = leerTexto("  ISBN: ");
        String titulo = leerTexto("  Título: ");
        String autor = leerTexto("  Autor: ");
        int ejemplares = leerEntero("  Cantidad de ejemplares: ");
        System.out.println("\n" + iconoResultado(biblioteca.registrarLibro(isbn, titulo, autor, ejemplares)));
    }

    private void listarCatalogo() {
        System.out.println("» Catálogo de libros");
        ListaEnlazada<Libro> catalogo = biblioteca.getCatalogo();
        if (catalogo.estaVacia()) {
            System.out.println("  (No hay libros registrados.)");
            return;
        }
        final int[] i = {1};
        catalogo.recorrer(libro -> {
            System.out.println("  " + (i[0]++) + ". " + libro);
            int reservas = biblioteca.reservasPendientes(libro.getIsbn());
            if (reservas > 0) {
                System.out.println("      ↳ " + reservas + " usuario(s) en lista de espera.");
            }
        });
    }

    private void buscarPorTitulo() {
        String texto = leerTexto("» Texto a buscar en el título: ");
        ListaEnlazada<Libro> resultados = biblioteca.buscarLibrosPorTitulo(texto);
        if (resultados.estaVacia()) {
            System.out.println("  No se encontraron libros que coincidan con \"" + texto + "\".");
        } else {
            System.out.println("  Resultados (" + resultados.tamanio() + "):");
            resultados.recorrer(libro -> System.out.println("   • " + libro));
        }
    }

    private void buscarPorIsbn() {
        String isbn = leerTexto("» ISBN a buscar: ");
        Libro libro = biblioteca.buscarLibroPorIsbn(isbn);
        if (libro == null) {
            System.out.println("  No existe un libro con ese ISBN.");
        } else {
            System.out.println("  Encontrado: " + libro);
        }
    }

    // ---------- Submenú de usuarios ----------

    private void menuUsuarios() {
        System.out.println("──── GESTIÓN DE USUARIOS ────");
        System.out.println("  1. Registrar usuario");
        System.out.println("  2. Listar usuarios");
        System.out.println("  3. Buscar por documento");
<<<<<<< HEAD
        System.out.println("  4. Grafo de usuarios");
=======
>>>>>>> ede2d02a6d2d840c7be6530b1bf5227e52bfdb18
        int op = leerEntero("Opción: ");
        System.out.println();
        switch (op) {
            case 1 -> registrarUsuario();
            case 2 -> listarUsuarios();
            case 3 -> buscarUsuario();
<<<<<<< HEAD
            case 4 -> menuGrafoUsuarios();
=======
>>>>>>> ede2d02a6d2d840c7be6530b1bf5227e52bfdb18
            default -> System.out.println("⚠  Opción no válida.");
        }
    }

<<<<<<< HEAD
    private void menuGrafoUsuarios() {
        System.out.println("──── GRAFO DE USUARIOS ────");
        System.out.println("  1. Agregar usuario al grafo");
        System.out.println("  2. Crear relación entre usuarios");
        System.out.println("  3. Ver vecinos de un usuario");
        System.out.println("  4. Recorrido BFS");
        System.out.println("  5. Recorrido DFS");
        System.out.println("  6. Camino mínimo entre usuarios");
        System.out.println("  7. Ver grafo completo");
        System.out.println("  8. Conectar usuarios por libro prestado");
        System.out.println("  9. Eliminar relación");
        System.out.println(" 10. Eliminar usuario del grafo");
        int op = leerEntero("Opción: ");
        System.out.println();
        switch (op) {
            case 1 -> agregarUsuarioAlGrafo();
            case 2 -> crearRelacionUsuarios();
            case 3 -> verVecinosUsuario();
            case 4 -> recorridoBFS();
            case 5 -> recorridoDFS();
            case 6 -> caminoMinimoUsuarios();
            case 7 -> verGrafoUsuarios();
            case 8 -> conectarPorLibroPrestado();
            case 9 -> eliminarRelacionUsuarios();
            case 10 -> eliminarUsuarioDelGrafo();
            default -> System.out.println("⚠  Opción no válida.");
        }
    }

    private void agregarUsuarioAlGrafo() {
        String doc = leerTexto("» Documento del usuario a agregar al grafo: ");
        System.out.println("\n" + iconoResultado(biblioteca.agregarUsuarioAlGrafo(doc)));
    }

    private void crearRelacionUsuarios() {
        String docA = leerTexto("» Documento del primer usuario: ");
        String docB = leerTexto("» Documento del segundo usuario: ");
        int peso = leerEntero("» Peso de la relación (entero positivo): ");
        System.out.println("\n" + iconoResultado(biblioteca.agregarRelacionEntreUsuarios(docA, docB, peso)));
    }

    private void verVecinosUsuario() {
        String doc = leerTexto("» Documento del usuario: ");
        var vecinos = biblioteca.obtenerVecinosUsuario(doc);
        if (vecinos.estaVacia()) {
            System.out.println("  El usuario no está en el grafo o no tiene vecinos.");
        } else {
            System.out.println("  Vecinos de " + doc + ":");
            vecinos.recorrer(v -> System.out.println("   • " + v));
        }
    }

    private void recorridoBFS() {
        String doc = leerTexto("» Documento de inicio (BFS): ");
        var recorrido = biblioteca.recorridoBFSUsuarios(doc);
        if (recorrido.estaVacia()) {
            System.out.println("  No se pudo realizar el recorrido (usuario no encontrado en el grafo).");
        } else {
            System.out.print("  BFS desde " + doc + ": ");
            recorrido.recorrer(d -> System.out.print(d + " → "));
            System.out.println("FIN");
        }
    }

    private void recorridoDFS() {
        String doc = leerTexto("» Documento de inicio (DFS): ");
        var recorrido = biblioteca.recorridoDFSUsuarios(doc);
        if (recorrido.estaVacia()) {
            System.out.println("  No se pudo realizar el recorrido (usuario no encontrado en el grafo).");
        } else {
            System.out.print("  DFS desde " + doc + ": ");
            recorrido.recorrer(d -> System.out.print(d + " → "));
            System.out.println("FIN");
        }
    }

    private void caminoMinimoUsuarios() {
        String origen = leerTexto("» Documento origen: ");
        String destino = leerTexto("» Documento destino: ");
        var camino = biblioteca.caminoMinimoEntreUsuarios(origen, destino);
        if (camino.estaVacia()) {
            System.out.println("  No existe camino entre esos usuarios en el grafo.");
        } else {
            System.out.print("  Camino mínimo: ");
            camino.recorrer(d -> System.out.print(d + " → "));
            System.out.println("FIN");
        }
    }

    private void verGrafoUsuarios() {
        System.out.println("» Grafo de usuarios");
        biblioteca.mostrarGrafoUsuarios();
    }

    private void conectarPorLibroPrestado() {
        String isbn = leerTexto("» ISBN del libro prestado: ");
        System.out.println("\n" + iconoResultado(biblioteca.conectarUsuariosPorLibroPrestado(isbn)));
    }

    private void eliminarRelacionUsuarios() {
        String docA = leerTexto("» Documento del primer usuario: ");
        String docB = leerTexto("» Documento del segundo usuario: ");
        System.out.println("\n" + iconoResultado(biblioteca.eliminarRelacionEntreUsuarios(docA, docB)));
    }

    private void eliminarUsuarioDelGrafo() {
        String doc = leerTexto("» Documento del usuario a eliminar del grafo: ");
        System.out.println("\n" + iconoResultado(biblioteca.eliminarUsuarioDelGrafo(doc)));
    }

=======
>>>>>>> ede2d02a6d2d840c7be6530b1bf5227e52bfdb18
    private void registrarUsuario() {
        System.out.println("» Registrar nuevo usuario");
        String doc = leerTexto("  Documento: ");
        String nombre = leerTexto("  Nombre: ");
        String correo = leerTexto("  Correo: ");
        System.out.println("\n" + iconoResultado(biblioteca.registrarUsuario(doc, nombre, correo)));
    }

    private void listarUsuarios() {
        System.out.println("» Usuarios registrados");
        if (biblioteca.getUsuarios().estaVacia()) {
            System.out.println("  (No hay usuarios registrados.)");
            return;
        }
        final int[] i = {1};
        biblioteca.getUsuarios().recorrer(u -> System.out.println("  " + (i[0]++) + ". " + u));
    }

    private void buscarUsuario() {
        String doc = leerTexto("» Documento a buscar: ");
        var usuario = biblioteca.buscarUsuario(doc);
        if (usuario == null) {
            System.out.println("  No existe un usuario con ese documento.");
        } else {
            System.out.println("  Encontrado: " + usuario);
        }
    }

    // ---------- Préstamos / devoluciones ----------

    private void prestarLibro() {
        System.out.println("» Prestar libro");
        String isbn = leerTexto("  ISBN del libro: ");
        String doc = leerTexto("  Documento del usuario: ");
        System.out.println("\n" + iconoResultado(biblioteca.prestarLibro(isbn, doc)));
    }

    private void devolverLibro() {
        System.out.println("» Devolver libro");
        String isbn = leerTexto("  ISBN del libro: ");
        String doc = leerTexto("  Documento del usuario: ");
        System.out.println("\n" + iconoResultado(biblioteca.devolverLibro(isbn, doc)));
    }

    private void verPrestamosActivos() {
        System.out.println("» Préstamos activos");
        if (biblioteca.getPrestamosActivos().estaVacia()) {
            System.out.println("  (No hay préstamos activos.)");
            return;
        }
        final int[] i = {1};
        biblioteca.getPrestamosActivos().recorrer(p ->
                System.out.println("  " + (i[0]++) + ". " + p));
    }

    private void verHistorial() {
        System.out.println("» Historial de acciones (de la más reciente a la más antigua)");
        if (biblioteca.getHistorial().estaVacia()) {
            System.out.println("  (Sin acciones registradas.)");
            return;
        }
        final int[] i = {1};
        biblioteca.getHistorial().recorrer(accion ->
                System.out.println("  " + (i[0]++) + ". " + accion));
    }

    // ==================== UTILIDADES DE ENTRADA ====================


    private String leerTexto(String prompt) {
        String entrada;
        do {
            System.out.print(prompt);
            entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                System.out.println("  ⚠  Este campo no puede estar vacío.");
            }
        } while (entrada.isEmpty());
        return entrada;
    }


    private int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            String entrada = sc.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Ingrese un número válido.");
            }
        }
    }

    /** Antepone un icono ✓ o ✗ según si el mensaje es de éxito o de error. */
    private String iconoResultado(String mensaje) {
        return (mensaje.startsWith("Error") ? "✗ " : "✓ ") + mensaje;
    }

    /** Pausa la ejecución hasta que el usuario presione Enter. */
    private void pausar() {
        System.out.print("\n(Presione Enter para continuar...)");
        sc.nextLine();
    }


    private void cargarDatosDeEjemplo() {
        biblioteca.registrarLibro("978-0131", "El Ingenioso Hidalgo", "Miguel de Cervantes", 2);
        biblioteca.registrarLibro("978-0262", "Introduction to Algorithms", "Cormen et al.", 1);
        biblioteca.registrarLibro("978-0596", "Clean Code", "Robert C. Martin", 3);
        biblioteca.registrarUsuario("1001", "Ana Pérez", "ana@correo.com");
        biblioteca.registrarUsuario("1002", "Luis Gómez", "luis@correo.com");
<<<<<<< HEAD
        biblioteca.registrarUsuario("1003", "Marta Ruiz", "marta@correo.com");

        biblioteca.agregarUsuarioAlGrafo("1001");
        biblioteca.agregarUsuarioAlGrafo("1002");
        biblioteca.agregarUsuarioAlGrafo("1003");
        biblioteca.agregarRelacionEntreUsuarios("1001", "1002", 5);
        biblioteca.agregarRelacionEntreUsuarios("1002", "1003", 3);
=======
>>>>>>> ede2d02a6d2d840c7be6530b1bf5227e52bfdb18
    }
}
