package estructuras;

import modelo.Libro;

public class ArbolLibros {
    private NodoLibro raiz;

    public void insertar(Libro libro) {
        raiz = insertar(raiz, libro);
    }

    private NodoLibro insertar(NodoLibro actual, Libro libro) {
        if (actual == null) {
            return new NodoLibro(libro);
        }
        int cmp = libro.getIsbn().compareTo(actual.dato.getIsbn());
        if (cmp < 0) {
            actual.izquierdo = insertar(actual.izquierdo, libro);
        } else if (cmp > 0) {
            actual.derecho = insertar(actual.derecho, libro);
        }
        // si cmp == 0 (mismo isbn), no se duplica
        return actual;
    }

    public Libro buscar(String isbn) {
        NodoLibro actual = raiz;
        while (actual != null) {
            int cmp = isbn.compareTo(actual.dato.getIsbn());
            if (cmp == 0) {
                return actual.dato;
            }
            actual = (cmp < 0) ? actual.izquierdo : actual.derecho;
        }
        return null;
    }

    public void recorridoInOrden() {
        recorridoInOrden(raiz);
    }

    private void recorridoInOrden(NodoLibro actual) {
        if (actual != null) {
            recorridoInOrden(actual.izquierdo);
            System.out.println(actual.dato);
            recorridoInOrden(actual.derecho);
        }
    }

    public void eliminar(String isbn) {
        raiz = eliminar(raiz, isbn);
    }

    private NodoLibro eliminar(NodoLibro actual, String isbn) {
        if (actual == null) {
            return null;
        }
        int cmp = isbn.compareTo(actual.dato.getIsbn());
        if (cmp < 0) {
            actual.izquierdo = eliminar(actual.izquierdo, isbn);
        } else if (cmp > 0) {
            actual.derecho = eliminar(actual.derecho, isbn);
        } else {
            // caso 1: sin hijos
            if (actual.izquierdo == null && actual.derecho == null) {
                return null;
            }
            // caso 2: un solo hijo
            if (actual.izquierdo == null) {
                return actual.derecho;
            }
            if (actual.derecho == null) {
                return actual.izquierdo;
            }
            // caso 3: dos hijos -> buscar el menor del subárbol derecho
            NodoLibro sucesor = minimo(actual.derecho);
            actual.dato = sucesor.dato;
            actual.derecho = eliminar(actual.derecho, sucesor.dato.getIsbn());
        }
        return actual;
    }

    private NodoLibro minimo(NodoLibro nodo) {
        while (nodo.izquierdo != null) {
            nodo = nodo.izquierdo;
        }
        return nodo;
    }
}
