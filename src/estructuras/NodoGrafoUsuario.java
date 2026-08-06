package estructuras;

import modelo.Usuario;

/**
 * Nodo (vértice) del grafo de usuarios con su lista de adyacencia.
 */
public class NodoGrafoUsuario {
    final Usuario usuario;
    final ListaEnlazada<AristaUsuario> adyacentes;

    NodoGrafoUsuario(Usuario usuario) {
        this.usuario = usuario;
        this.adyacentes = new ListaEnlazada<>();
    }
}
