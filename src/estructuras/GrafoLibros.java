package estructuras;

import modelo.Libro;

/**
 * Grafo no dirigido y ponderado de libros de la biblioteca.
 * <p>
 * Cada vértice es un {@link Libro} identificado por su ISBN.
 * Las aristas modelan relaciones entre libros (autor en común, libros leídos juntos, recomendaciones, etc.).
 * </p>
 */
public class GrafoLibros {

    private final ListaEnlazada<NodoGrafoLibro> vertices;

    public GrafoLibros() {
        this.vertices = new ListaEnlazada<>();
    }

    public boolean agregarLibro(Libro libro) {
        if (libro == null || libro.getIsbn() == null || libro.getIsbn().isBlank()) {
            return false;
        }
        if (existeLibro(libro.getIsbn())) {
            return false;
        }
        vertices.agregar(new NodoGrafoLibro(libro));
        return true;
    }

    public boolean eliminarLibro(String isbn) {
        if (!existeLibro(isbn)) {
            return false;
        }
        vertices.recorrer(vertice ->
                vertice.adyacentes.eliminarSi(a -> a.isbnDestino.equalsIgnoreCase(isbn))
        );
        vertices.eliminarSi(v -> v.libro.getIsbn().equalsIgnoreCase(isbn));
        return true;
    }

    public Libro buscarLibro(String isbn) {
        NodoGrafoLibro nodo = buscarNodo(isbn);
        return nodo == null ? null : nodo.libro;
    }

    public boolean existeLibro(String isbn) {
        return buscarNodo(isbn) != null;
    }

    public int cantidadLibros() {
        return vertices.tamanio();
    }

    public boolean agregarRelacion(String isbnA, String isbnB, int peso) {
        if (peso <= 0 || isbnA == null || isbnB == null) {
            return false;
        }
        if (isbnA.equalsIgnoreCase(isbnB)) {
            return false;
        }
        NodoGrafoLibro nodoA = buscarNodo(isbnA);
        NodoGrafoLibro nodoB = buscarNodo(isbnB);
        if (nodoA == null || nodoB == null) {
            return false;
        }
        agregarOActualizarArista(nodoA, nodoB.libro.getIsbn(), peso);
        agregarOActualizarArista(nodoB, nodoA.libro.getIsbn(), peso);
        return true;
    }

    public boolean eliminarRelacion(String isbnA, String isbnB) {
        NodoGrafoLibro nodoA = buscarNodo(isbnA);
        NodoGrafoLibro nodoB = buscarNodo(isbnB);
        if (nodoA == null || nodoB == null) {
            return false;
        }
        boolean eliminadaA = nodoA.adyacentes.eliminarSi(a -> a.isbnDestino.equalsIgnoreCase(isbnB));
        boolean eliminadaB = nodoB.adyacentes.eliminarSi(a -> a.isbnDestino.equalsIgnoreCase(isbnA));
        return eliminadaA || eliminadaB;
    }

    public boolean tieneRelacion(String isbnA, String isbnB) {
        NodoGrafoLibro nodoA = buscarNodo(isbnA);
        if (nodoA == null) {
            return false;
        }
        return nodoA.adyacentes.existe(a -> a.isbnDestino.equalsIgnoreCase(isbnB));
    }

    public int obtenerPesoRelacion(String isbnA, String isbnB) {
        NodoGrafoLibro nodoA = buscarNodo(isbnA);
        if (nodoA == null) {
            return -1;
        }
        AristaLibro arista = nodoA.adyacentes.buscar(a -> a.isbnDestino.equalsIgnoreCase(isbnB));
        return arista == null ? -1 : arista.peso;
    }

    public int cantidadRelaciones() {
        int[] total = {0};
        vertices.recorrer(v -> total[0] += v.adyacentes.tamanio());
        return total[0] / 2;
    }

    public ListaEnlazada<String> obtenerVecinos(String isbn) {
        ListaEnlazada<String> vecinos = new ListaEnlazada<>();
        NodoGrafoLibro nodo = buscarNodo(isbn);
        if (nodo == null) {
            return vecinos;
        }
        nodo.adyacentes.recorrer(arista -> vecinos.agregar(arista.isbnDestino));
        return vecinos;
    }

    public ListaEnlazada<String> recorridoBFS(String isbnInicio) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        if (!existeLibro(isbnInicio)) {
            return resultado;
        }

        ListaEnlazada<String> visitados = new ListaEnlazada<>();
        Cola<String> cola = new Cola<>();
        cola.encolar(isbnInicio);
        marcarVisitado(visitados, isbnInicio);

        while (!cola.estaVacia()) {
            String actual = cola.desencolar();
            resultado.agregar(actual);
            NodoGrafoLibro nodo = buscarNodo(actual);
            nodo.adyacentes.recorrer(arista -> {
                if (!estaVisitado(visitados, arista.isbnDestino)) {
                    marcarVisitado(visitados, arista.isbnDestino);
                    cola.encolar(arista.isbnDestino);
                }
            });
        }
        return resultado;
    }

    public ListaEnlazada<String> recorridoDFS(String isbnInicio) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        if (!existeLibro(isbnInicio)) {
            return resultado;
        }
        ListaEnlazada<String> visitados = new ListaEnlazada<>();
        dfsRecursivo(isbnInicio, visitados, resultado);
        return resultado;
    }

    public ListaEnlazada<String> caminoMinimo(String origen, String destino) {
        ListaEnlazada<String> camino = new ListaEnlazada<>();
        if (!existeLibro(origen) || !existeLibro(destino)) {
            return camino;
        }
        if (origen.equalsIgnoreCase(destino)) {
            camino.agregar(origen);
            return camino;
        }

        ListaEnlazada<EstadoDistancia> estados = new ListaEnlazada<>();
        ListaEnlazada<String> visitados = new ListaEnlazada<>();

        vertices.recorrer(v -> estados.agregar(
                new EstadoDistancia(v.libro.getIsbn(), Integer.MAX_VALUE, null)
        ));

        EstadoDistancia inicio = buscarEstado(estados, origen);
        inicio.distancia = 0;

        while (true) {
            EstadoDistancia actual = minimoNoVisitado(estados, visitados);
            if (actual == null || actual.distancia == Integer.MAX_VALUE) {
                break;
            }
            marcarVisitado(visitados, actual.isbn);

            if (actual.isbn.equalsIgnoreCase(destino)) {
                break;
            }

            NodoGrafoLibro nodo = buscarNodo(actual.isbn);
            nodo.adyacentes.recorrer(arista -> {
                if (!estaVisitado(visitados, arista.isbnDestino)) {
                    int nuevaDistancia = actual.distancia + arista.peso;
                    EstadoDistancia destinoEstado = buscarEstado(estados, arista.isbnDestino);
                    if (destinoEstado != null && nuevaDistancia < destinoEstado.distancia) {
                        destinoEstado.distancia = nuevaDistancia;
                        destinoEstado.anterior = actual.isbn;
                    }
                }
            });
        }

        EstadoDistancia destinoEstado = buscarEstado(estados, destino);
        if (destinoEstado == null || destinoEstado.distancia == Integer.MAX_VALUE) {
            return camino;
        }

        Pila<String> pila = new Pila<>();
        String actual = destino;
        while (actual != null) {
            pila.apilar(actual);
            EstadoDistancia estado = buscarEstado(estados, actual);
            actual = estado == null ? null : estado.anterior;
        }
        while (!pila.estaVacia()) {
            camino.agregar(pila.desapilar());
        }
        return camino;
    }

    public void mostrarGrafo() {
        if (vertices.estaVacia()) {
            System.out.println("  (El grafo de libros está vacío.)");
            return;
        }
        vertices.recorrer(vertice -> {
            System.out.print("  " + vertice.libro.getIsbn()
                    + " [" + vertice.libro.getTitulo() + "] → ");
            if (vertice.adyacentes.estaVacia()) {
                System.out.println("(sin conexiones)");
            } else {
                vertice.adyacentes.recorrer(arista ->
                        System.out.print(arista.isbnDestino + "(peso:" + arista.peso + ") ")
                );
                System.out.println();
            }
        });
    }

    // ==================== MÉTODOS PRIVADOS ====================

    private NodoGrafoLibro buscarNodo(String isbn) {
        return vertices.buscar(v -> v.libro.getIsbn().equalsIgnoreCase(isbn));
    }

    private void agregarOActualizarArista(NodoGrafoLibro origen, String isbnDestino, int peso) {
        AristaLibro existente = origen.adyacentes.buscar(a -> a.isbnDestino.equalsIgnoreCase(isbnDestino));
        if (existente != null) {
            existente.peso = peso;
        } else {
            origen.adyacentes.agregar(new AristaLibro(isbnDestino, peso));
        }
    }

    private void dfsRecursivo(String isbn, ListaEnlazada<String> visitados, ListaEnlazada<String> resultado) {
        if (estaVisitado(visitados, isbn)) {
            return;
        }
        marcarVisitado(visitados, isbn);
        resultado.agregar(isbn);
        NodoGrafoLibro nodo = buscarNodo(isbn);
        nodo.adyacentes.recorrer(arista -> {
            if (!estaVisitado(visitados, arista.isbnDestino)) {
                dfsRecursivo(arista.isbnDestino, visitados, resultado);
            }
        });
    }

    private void marcarVisitado(ListaEnlazada<String> visitados, String isbn) {
        visitados.agregar(isbn);
    }

    private boolean estaVisitado(ListaEnlazada<String> visitados, String isbn) {
        return visitados.existe(i -> i.equalsIgnoreCase(isbn));
    }

    private EstadoDistancia buscarEstado(
            ListaEnlazada<EstadoDistancia> estados,
            String isbn) {

        return estados.buscar(e -> e.isbn.equalsIgnoreCase(isbn));
    }

    private EstadoDistancia minimoNoVisitado(
            ListaEnlazada<EstadoDistancia> estados,
            ListaEnlazada<String> visitados) {

        EstadoDistancia minimo = null;

        for (int i = 0; i < estados.tamanio(); i++) {
            EstadoDistancia actual = estados.obtener(i);

            if (!estaVisitado(visitados, actual.isbn)
                    && (minimo == null || actual.distancia < minimo.distancia)) {
                minimo = actual;
            }
        }

        return minimo;
    }

    private static class EstadoDistancia {
        final String isbn;
        int distancia;
        String anterior;

        EstadoDistancia(String isbn, int distancia, String anterior) {
            this.isbn = isbn;
            this.distancia = distancia;
            this.anterior = anterior;
        }
    }
}
