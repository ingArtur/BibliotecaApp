package estructuras;

import modelo.Libro;

/**
 * Nodo (vértice) del grafo de libros con su lista de adyacencia.
 */
public class NodoGrafoLibro {
    final Libro libro;
    final ListaEnlazada<AristaLibro> adyacentes;

    NodoGrafoLibro(Libro libro) {
        this.libro = libro;
        this.adyacentes = new ListaEnlazada<>();
    }
}
