package estructuras;

import modelo.Usuario;

public class ArbolUsuarios {
    private NodoUsuario raiz;

    public void insertar(Usuario usuario) {
        raiz = insertar(raiz, usuario);
    }

    private NodoUsuario insertar(NodoUsuario actual, Usuario usuario) {
        if (actual == null) {
            return new NodoUsuario(usuario);
        }
        int cmp = usuario.getDocumento().compareTo(actual.dato.getDocumento());
        if (cmp < 0) {
            actual.izquierdo = insertar(actual.izquierdo, usuario);
        } else if (cmp > 0) {
            actual.derecho = insertar(actual.derecho, usuario);
        }
        return actual;
    }

    public Usuario buscar(String documento) {
        NodoUsuario actual = raiz;
        while (actual != null) {
            int cmp = documento.compareTo(actual.dato.getDocumento());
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

    private void recorridoInOrden(NodoUsuario actual) {
        if (actual != null) {
            recorridoInOrden(actual.izquierdo);
            System.out.println(actual.dato);
            recorridoInOrden(actual.derecho);
        }
    }

    public void eliminar(String documento) {
        raiz = eliminar(raiz, documento);
    }

    private NodoUsuario eliminar(NodoUsuario actual, String documento) {
        if (actual == null) {
            return null;
        }
        int cmp = documento.compareTo(actual.dato.getDocumento());
        if (cmp < 0) {
            actual.izquierdo = eliminar(actual.izquierdo, documento);
        } else if (cmp > 0) {
            actual.derecho = eliminar(actual.derecho, documento);
        } else {
            if (actual.izquierdo == null && actual.derecho == null) {
                return null;
            }
            if (actual.izquierdo == null) {
                return actual.derecho;
            }
            if (actual.derecho == null) {
                return actual.izquierdo;
            }
            NodoUsuario sucesor = minimo(actual.derecho);
            actual.dato = sucesor.dato;
            actual.derecho = eliminar(actual.derecho, sucesor.dato.getDocumento());
        }
        return actual;
    }

    private NodoUsuario minimo(NodoUsuario nodo) {
        while (nodo.izquierdo != null) {
            nodo = nodo.izquierdo;
        }
        return nodo;
    }
}
