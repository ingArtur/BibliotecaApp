package estructuras;

import modelo.Libro;

public class NodoLibro {
    Libro dato;
    NodoLibro izquierdo;
    NodoLibro derecho;

    NodoLibro(Libro dato) {
        this.dato = dato;
        this.izquierdo = null;
        this.derecho = null;
    }
}
