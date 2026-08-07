package ui;

import estructuras.Cola;
import estructuras.GrafoLibros;
import estructuras.GrafoUsuarios;
import estructuras.ListaEnlazada;
import estructuras.Pila;
import modelo.Libro;
import servicio.Biblioteca;

public class Pruebas {

    private static int pasadas = 0;
    private static int fallidas = 0;

    public  static void main(String[] args) {
        System.out.println("__________________________________________________");
        System.out.println("        PRUEBAS DEL SISTEMA DE BIBLIOTECA");
        System.out.println("__________________________________________________\n");

        probarListaEnlazada();
        probarPila();
        probarCola();
        probarOperacionesBiblioteca();
        probarFlujoReservasFIFO();
        probarArbolLibros();
        probarArbolUsuarios();
        probarGrafoUsuarios();
        probarGrafoLibros();

        System.out.println("\n___________________________________________________");
        System.out.println("  RESUMEN: " + pasadas + " pruebas OK, " + fallidas + " fallidas.");
        System.out.println("______________________________________________________");
    }

    // ---------- Pruebas de la Lista Enlazada ----------

    private static void probarListaEnlazada() {
        System.out.println("--- Lista Enlazada ---");
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        verificar("Lista nueva está vacía", lista.estaVacia());

        lista.agregar("A");
        lista.agregar("B");
        lista.agregar("C");
        verificar("Tamaño tras 3 inserciones es 3", lista.tamanio() == 3);
        verificar("Obtener índice 0 devuelve 'A'", lista.obtener(0).equals("A"));
        verificar("Obtener índice 2 devuelve 'C'", lista.obtener(2).equals("C"));
        verificar("Existe 'B'", lista.existe(s -> s.equals("B")));

        lista.eliminarSi(s -> s.equals("B"));
        verificar("Tras eliminar 'B' el tamaño es 2", lista.tamanio() == 2);
        verificar("'B' ya no existe", !lista.existe(s -> s.equals("B")));
        verificar("Eliminar la cabeza 'A' funciona", lista.eliminarSi(s -> s.equals("A")));
        verificar("Tamaño final es 1", lista.tamanio() == 1);
        System.out.println();
    }

    // ---------- Pruebas de la Pila ----------
    private static void probarPila() {
        System.out.println("--- Pila (LIFO) ---");
        Pila<Integer> pila = new Pila<>();
        verificar("Pila nueva está vacía", pila.estaVacia());

        pila.apilar(1);
        pila.apilar(2);
        pila.apilar(3);
        verificar("La cima es 3 (último en entrar)", pila.cima() == 3);
        verificar("Desapilar devuelve 3", pila.desapilar() == 3);
        verificar("Desapilar devuelve 2", pila.desapilar() == 2);
        verificar("Tamaño tras desapilar dos es 1", pila.tamanio() == 1);
        System.out.println();
    }

    // ---------- Pruebas de la Cola ----------
    private static void probarCola() {
        System.out.println("--- Cola (FIFO) ---");
        Cola<String> cola = new Cola<>();
        verificar("Cola nueva está vacía", cola.estaVacia());

        cola.encolar("primero");
        cola.encolar("segundo");
        cola.encolar("tercero");
        verificar("El frente es 'primero'", cola.frente().equals("primero"));
        verificar("Desencolar devuelve 'primero'", cola.desencolar().equals("primero"));
        verificar("Desencolar devuelve 'segundo'", cola.desencolar().equals("segundo"));
        verificar("Tamaño tras desencolar dos es 1", cola.tamanio() == 1);
        System.out.println();
    }
    // ---------- Pruebas de operaciones ----------
    private static void probarOperacionesBiblioteca() {
        System.out.println("--- Operaciones de la Biblioteca ---");
        Biblioteca b = new Biblioteca();

        b.registrarLibro("L1", "Java Básico", "Autor 1", 2);
        verificar("Libro registrado existe en el catálogo", b.buscarLibroPorIsbn("L1") != null);
        verificar("Registrar ISBN duplicado da error",
                b.registrarLibro("L1", "Otro", "x", 1).startsWith("Error"));

        b.registrarUsuario("D1", "Carlos", "c@c.com");
        verificar("Usuario registrado existe", b.buscarUsuario("D1") != null);

        verificar("Préstamo válido se realiza",
                b.prestarLibro("L1", "D1").startsWith("Préstamo realizado"));
        verificar("Inventario baja a 1 disponible",
                b.buscarLibroPorIsbn("L1").getEjemplaresDisponibles() == 1);
        verificar("Préstamo de libro inexistente da error",
                b.prestarLibro("ZZZ", "D1").startsWith("Error"));

        verificar("Devolución válida se registra",
                b.devolverLibro("L1", "D1").startsWith("Devolución registrada"));
        verificar("Inventario vuelve a 2 disponibles",
                b.buscarLibroPorIsbn("L1").getEjemplaresDisponibles() == 2);
        System.out.println();
    }

    // ---------- Prueba del flujo----------
    private static void probarFlujoReservasFIFO() {
        System.out.println("--- Flujo de Reservas (FIFO) ---");
        Biblioteca b = new Biblioteca();
        b.registrarLibro("U1", "Único", "Autor", 1); // un solo ejemplar
        b.registrarUsuario("A", "Ana", "a@a.com");
        b.registrarUsuario("L", "Luis", "l@l.com");

        b.prestarLibro("U1", "A"); // Ana toma el único ejemplar
        b.prestarLibro("U1", "L"); // Luis no tiene stock → entra a la cola
        verificar("Luis quedó en lista de espera", b.reservasPendientes("U1") == 1);

        b.devolverLibro("U1", "A"); // Ana devuelve → debe atenderse a Luis
        verificar("La reserva se atendió automáticamente", b.reservasPendientes("U1") == 0);
        verificar("Ahora Luis tiene el libro prestado",
                b.getPrestamosActivos().existe(p -> p.getDocumentoUsuario().equals("L")));
        System.out.println();
    }

    private static void probarArbolLibros() {
        System.out.println("--- Árbol de Libros (BST) ---");
        Biblioteca b = new Biblioteca();

        b.registrarLibroEnArbol(new Libro("L3", "Rayuela", "Cortázar", 2));
        b.registrarLibroEnArbol(new Libro("L1", "El Quijote", "Cervantes", 3));
        b.registrarLibroEnArbol(new Libro("L2", "Cien años de soledad", "García Márquez", 1));

        verificar("Buscar L1 encuentra El Quijote",
                b.buscarLibroEnArbol("L1").getTitulo().equals("El Quijote"));
        verificar("Buscar un ISBN inexistente da null", b.buscarLibroEnArbol("ZZZ") == null);

        System.out.println("  Listado ordenado por ISBN:");
        b.listarLibrosOrdenadosPorIsbn(); // debe salir L1, L2, L3

        b.eliminarLibroDelArbol("L2");
        verificar("Tras eliminar L2 ya no se encuentra", b.buscarLibroEnArbol("L2") == null);
        System.out.println();
    }

    private static void probarArbolUsuarios() {
        System.out.println("--- Árbol de Usuarios (BST) ---");
        Biblioteca b = new Biblioteca();

        b.registrarUsuarioEnArbol(new modelo.Usuario("D3", "Marta", "marta@mail.com"));
        b.registrarUsuarioEnArbol(new modelo.Usuario("D1", "Carlos", "carlos@mail.com"));
        b.registrarUsuarioEnArbol(new modelo.Usuario("D2", "Ana", "ana@mail.com"));

        verificar("Buscar D1 encuentra Carlos",
                b.buscarUsuarioEnArbol("D1").getNombre().equals("Carlos"));
        verificar("Buscar un documento inexistente da null", b.buscarUsuarioEnArbol("ZZZ") == null);

        System.out.println("  Listado ordenado por documento:");
        b.listarUsuariosOrdenadosPorDocumento();

        b.eliminarUsuarioDelArbol("D2");
        verificar("Tras eliminar D2 ya no se encuentra", b.buscarUsuarioEnArbol("D2") == null);
        System.out.println();
    }

    private static void probarGrafoUsuarios() {
        System.out.println("--- Grafo de Usuarios ---");
        GrafoUsuarios grafo = new GrafoUsuarios();

        grafo.agregarUsuario(new modelo.Usuario("1001", "Ana", "ana@mail.com"));
        grafo.agregarUsuario(new modelo.Usuario("1002", "Luis", "luis@mail.com"));
        grafo.agregarUsuario(new modelo.Usuario("1003", "Marta", "marta@mail.com"));
        verificar("El grafo tiene 3 usuarios", grafo.cantidadUsuarios() == 3);
        verificar("Buscar 1002 encuentra a Luis",
                grafo.buscarUsuario("1002").getNombre().equals("Luis"));

        grafo.agregarRelacion("1001", "1002", 5);
        grafo.agregarRelacion("1002", "1003", 3);
        verificar("Hay 2 relaciones en el grafo", grafo.cantidadRelaciones() == 2);
        verificar("1001 está relacionado con 1002", grafo.tieneRelacion("1001", "1002"));
        verificar("La relación es bidireccional", grafo.tieneRelacion("1002", "1001"));
        verificar("El peso entre 1001 y 1002 es 5", grafo.obtenerPesoRelacion("1001", "1002") == 5);

        ListaEnlazada<String> vecinos = grafo.obtenerVecinos("1002");
        verificar("1002 tiene 2 vecinos", vecinos.tamanio() == 2);

        ListaEnlazada<String> bfs = grafo.recorridoBFS("1001");
        verificar("BFS desde 1001 visita los 3 nodos", bfs.tamanio() == 3);

        ListaEnlazada<String> dfs = grafo.recorridoDFS("1001");
        verificar("DFS desde 1001 visita los 3 nodos", dfs.tamanio() == 3);

        ListaEnlazada<String> camino = grafo.caminoMinimo("1001", "1003");
        verificar("Camino mínimo 1001→1003 tiene 3 nodos", camino.tamanio() == 3);
        verificar("Camino mínimo pasa por 1002", camino.obtener(1).equals("1002"));

        grafo.eliminarRelacion("1001", "1002");
        verificar("Tras eliminar relación ya no existe", !grafo.tieneRelacion("1001", "1002"));

        grafo.eliminarUsuario("1003");
        verificar("Tras eliminar 1003 quedan 2 usuarios", grafo.cantidadUsuarios() == 2);
        verificar("1002 ya no tiene relación con 1003", !grafo.tieneRelacion("1002", "1003"));

        System.out.println("  Visualización del grafo (integración Biblioteca):");
        Biblioteca b = new Biblioteca();
        b.registrarUsuario("A1", "Carlos", "c@c.com");
        b.registrarUsuario("A2", "Diana", "d@d.com");
        b.agregarUsuarioAlGrafo("A1");
        b.agregarUsuarioAlGrafo("A2");
        b.agregarRelacionEntreUsuarios("A1", "A2", 4);
        verificar("Integración Biblioteca: relación creada",
                b.getGrafoUsuarios().tieneRelacion("A1", "A2"));

        b.registrarLibro("G1", "Grafo Intro", "Autor", 2);
        b.prestarLibro("G1", "A1");
        b.prestarLibro("G1", "A2");
        String msg = b.conectarUsuariosPorLibroPrestado("G1");
        verificar("Conexión por préstamo compartido funciona", msg.contains("relación"));
        System.out.println();
    }

    private static void probarGrafoLibros() {
        System.out.println("--- Grafo de Libros ---");
        Biblioteca b = new Biblioteca();

        b.registrarLibro("L1", "El Quijote", "Cervantes", 2);
        b.registrarLibro("L2", "Cien años de soledad", "García Márquez", 2);
        b.registrarLibro("L3", "Rayuela", "Cortázar", 1);

        verificar("Agregar libro al grafo funciona",
                b.agregarLibroAlGrafo("L1").startsWith("Libro"));
        verificar("Buscar L1 en el grafo devuelve un libro",
                b.buscarLibroEnGrafo("L1") != null);
        verificar("El grafo de libros tiene 1 vértice", b.getGrafoLibros().cantidadLibros() == 1);

        b.agregarLibroAlGrafo("L2");
        b.agregarRelacionEntreLibros("L1", "L2", 7);
        verificar("Relación entre L1 y L2 creada", b.getGrafoLibros().tieneRelacion("L1", "L2"));
        verificar("Peso de relación L1-L2 es 7",
                b.getGrafoLibros().obtenerPesoRelacion("L1", "L2") == 7);

        var vecinos = b.obtenerVecinosLibro("L1");
        verificar("L1 tiene 1 vecino", vecinos.tamanio() == 1);

        b.agregarLibroAlGrafo("L3");
        b.agregarRelacionEntreLibros("L2", "L3", 4);
        var bfs = b.recorridoBFSLibros("L1");
        verificar("BFS desde L1 visita los 3 libros", bfs.tamanio() == 3);

        var dfs = b.recorridoDFSLibros("L1");
        verificar("DFS desde L1 visita los 3 libros", dfs.tamanio() == 3);

        var camino = b.caminoMinimoEntreLibros("L1", "L3");
        verificar("Camino mínimo L1→L3 tiene 3 nodos", camino.tamanio() == 3);

        b.eliminarRelacionEntreLibros("L1", "L2");
        verificar("Eliminar relación entre L1 y L2 funciona",
                !b.getGrafoLibros().tieneRelacion("L1", "L2"));

        b.eliminarLibroDelGrafo("L3");
        verificar("Eliminar L3 del grafo funciona",
                !b.getGrafoLibros().existeLibro("L3"));
        System.out.println();
    }

    private static void verificar(String descripcion, boolean condicion) {
        if (condicion) {
            pasadas++;
            System.out.println("  [OK]    " + descripcion);
        } else {
            fallidas++;
            System.out.println("  [FALLO] " + descripcion);
        }
    }

}
