package estructuras;

import modelo.Usuario;

public class NodoUsuario {
    Usuario dato;
    NodoUsuario izquierdo;
    NodoUsuario derecho;

    NodoUsuario(Usuario dato) {
        this.dato = dato;
        this.izquierdo = null;
        this.derecho = null;
    }
}
