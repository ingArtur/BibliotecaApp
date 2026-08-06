package estructuras;

import modelo.Usuario;

/**
 * Grafo no dirigido y ponderado de usuarios de la biblioteca.
 * <p>
 * Cada vértice es un {@link Usuario} identificado por su documento.
 * Las aristas modelan relaciones entre usuarios (afinidad lectora, recomendaciones
 * mutuas, usuarios que han leído los mismos libros, etc.).
 * </p>
 * <p>
 * Implementación: lista de adyacencia con {@link ListaEnlazada}.
 * </p>
 */
public class GrafoUsuarios {

    private final ListaEnlazada<NodoGrafoUsuario> vertices;

    public GrafoUsuarios() {
        this.vertices = new ListaEnlazada<>();
    }

    // ==================== OPERACIONES SOBRE VÉRTICES ====================

    public boolean agregarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getDocumento() == null || usuario.getDocumento().isBlank()) {
            return false;
        }
        if (existeUsuario(usuario.getDocumento())) {
            return false;
        }
        vertices.agregar(new NodoGrafoUsuario(usuario));
        return true;
    }

    public boolean eliminarUsuario(String documento) {
        if (!existeUsuario(documento)) {
            return false;
        }
        vertices.recorrer(vertice ->
                vertice.adyacentes.eliminarSi(a -> a.documentoDestino.equalsIgnoreCase(documento))
        );
        vertices.eliminarSi(v -> v.usuario.getDocumento().equalsIgnoreCase(documento));
        return true;
    }

    public Usuario buscarUsuario(String documento) {
        NodoGrafoUsuario nodo = buscarNodo(documento);
        return nodo == null ? null : nodo.usuario;
    }

    public boolean existeUsuario(String documento) {
        return buscarNodo(documento) != null;
    }

    public int cantidadUsuarios() {
        return vertices.tamanio();
    }

    // ==================== OPERACIONES SOBRE ARISTAS ====================

    public boolean agregarRelacion(String docA, String docB, int peso) {
        if (peso <= 0 || docA == null || docB == null) {
            return false;
        }
        if (docA.equalsIgnoreCase(docB)) {
            return false;
        }
        NodoGrafoUsuario nodoA = buscarNodo(docA);
        NodoGrafoUsuario nodoB = buscarNodo(docB);
        if (nodoA == null || nodoB == null) {
            return false;
        }
        agregarOActualizarArista(nodoA, nodoB.usuario.getDocumento(), peso);
        agregarOActualizarArista(nodoB, nodoA.usuario.getDocumento(), peso);
        return true;
    }

    public boolean eliminarRelacion(String docA, String docB) {
        NodoGrafoUsuario nodoA = buscarNodo(docA);
        NodoGrafoUsuario nodoB = buscarNodo(docB);
        if (nodoA == null || nodoB == null) {
            return false;
        }
        boolean eliminadaA = nodoA.adyacentes.eliminarSi(a -> a.documentoDestino.equalsIgnoreCase(docB));
        boolean eliminadaB = nodoB.adyacentes.eliminarSi(a -> a.documentoDestino.equalsIgnoreCase(docA));
        return eliminadaA || eliminadaB;
    }

    public boolean tieneRelacion(String docA, String docB) {
        NodoGrafoUsuario nodoA = buscarNodo(docA);
        if (nodoA == null) {
            return false;
        }
        return nodoA.adyacentes.existe(a -> a.documentoDestino.equalsIgnoreCase(docB));
    }

    public int obtenerPesoRelacion(String docA, String docB) {
        NodoGrafoUsuario nodoA = buscarNodo(docA);
        if (nodoA == null) {
            return -1;
        }
        AristaUsuario arista = nodoA.adyacentes.buscar(a -> a.documentoDestino.equalsIgnoreCase(docB));
        return arista == null ? -1 : arista.peso;
    }

    public int cantidadRelaciones() {
        int[] total = {0};
        vertices.recorrer(v -> total[0] += v.adyacentes.tamanio());
        return total[0] / 2;
    }

    public ListaEnlazada<String> obtenerVecinos(String documento) {
        ListaEnlazada<String> vecinos = new ListaEnlazada<>();
        NodoGrafoUsuario nodo = buscarNodo(documento);
        if (nodo == null) {
            return vecinos;
        }
        nodo.adyacentes.recorrer(arista -> vecinos.agregar(arista.documentoDestino));
        return vecinos;
    }

    // ==================== RECORRIDOS Y CAMINOS ====================

    public ListaEnlazada<String> recorridoBFS(String documentoInicio) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        if (!existeUsuario(documentoInicio)) {
            return resultado;
        }

        ListaEnlazada<String> visitados = new ListaEnlazada<>();
        Cola<String> cola = new Cola<>();
        cola.encolar(documentoInicio);
        marcarVisitado(visitados, documentoInicio);

        while (!cola.estaVacia()) {
            String actual = cola.desencolar();
            resultado.agregar(actual);
            NodoGrafoUsuario nodo = buscarNodo(actual);
            nodo.adyacentes.recorrer(arista -> {
                if (!estaVisitado(visitados, arista.documentoDestino)) {
                    marcarVisitado(visitados, arista.documentoDestino);
                    cola.encolar(arista.documentoDestino);
                }
            });
        }
        return resultado;
    }

    public ListaEnlazada<String> recorridoDFS(String documentoInicio) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        if (!existeUsuario(documentoInicio)) {
            return resultado;
        }
        ListaEnlazada<String> visitados = new ListaEnlazada<>();
        dfsRecursivo(documentoInicio, visitados, resultado);
        return resultado;
    }

    /**
     * Calcula el camino de menor costo entre dos usuarios usando Dijkstra.
     *
     * @return lista con los documentos del camino, vacía si no existe conexión
     */
    public ListaEnlazada<String> caminoMinimo(String origen, String destino) {
        ListaEnlazada<String> camino = new ListaEnlazada<>();
        if (!existeUsuario(origen) || !existeUsuario(destino)) {
            return camino;
        }
        if (origen.equalsIgnoreCase(destino)) {
            camino.agregar(origen);
            return camino;
        }

        ListaEnlazada<EstadoDistancia> estados = new ListaEnlazada<>();
        ListaEnlazada<String> visitados = new ListaEnlazada<>();

        vertices.recorrer(v -> estados.agregar(
                new EstadoDistancia(v.usuario.getDocumento(), Integer.MAX_VALUE, null)
        ));

        EstadoDistancia inicio = buscarEstado(estados, origen);
        inicio.distancia = 0;

        while (true) {
            EstadoDistancia actual = minimoNoVisitado(estados, visitados);
            if (actual == null || actual.distancia == Integer.MAX_VALUE) {
                break;
            }
            marcarVisitado(visitados, actual.documento);

            if (actual.documento.equalsIgnoreCase(destino)) {
                break;
            }

            NodoGrafoUsuario nodo = buscarNodo(actual.documento);
            nodo.adyacentes.recorrer(arista -> {
                if (!estaVisitado(visitados, arista.documentoDestino)) {
                    int nuevaDistancia = actual.distancia + arista.peso;
                    EstadoDistancia destinoEstado = buscarEstado(estados, arista.documentoDestino);
                    if (destinoEstado != null && nuevaDistancia < destinoEstado.distancia) {
                        destinoEstado.distancia = nuevaDistancia;
                        destinoEstado.anterior = actual.documento;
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
            System.out.println("  (El grafo de usuarios está vacío.)");
            return;
        }
        vertices.recorrer(vertice -> {
            System.out.print("  " + vertice.usuario.getDocumento()
                    + " [" + vertice.usuario.getNombre() + "] → ");
            if (vertice.adyacentes.estaVacia()) {
                System.out.println("(sin conexiones)");
            } else {
                vertice.adyacentes.recorrer(arista ->
                        System.out.print(arista.documentoDestino + "(peso:" + arista.peso + ") ")
                );
                System.out.println();
            }
        });
    }

    // ==================== MÉTODOS PRIVADOS ====================

    private NodoGrafoUsuario buscarNodo(String documento) {
        return vertices.buscar(v -> v.usuario.getDocumento().equalsIgnoreCase(documento));
    }

    private void agregarOActualizarArista(NodoGrafoUsuario origen, String docDestino, int peso) {
        AristaUsuario existente = origen.adyacentes.buscar(a -> a.documentoDestino.equalsIgnoreCase(docDestino));
        if (existente != null) {
            existente.peso = peso;
        } else {
            origen.adyacentes.agregar(new AristaUsuario(docDestino, peso));
        }
    }

    private void dfsRecursivo(String documento, ListaEnlazada<String> visitados, ListaEnlazada<String> resultado) {
        marcarVisitado(visitados, documento);
        resultado.agregar(documento);
        NodoGrafoUsuario nodo = buscarNodo(documento);
        nodo.adyacentes.recorrer(arista -> {
            if (!estaVisitado(visitados, arista.documentoDestino)) {
                dfsRecursivo(arista.documentoDestino, visitados, resultado);
            }
        });
    }

    private boolean estaVisitado(ListaEnlazada<String> visitados, String documento) {
        return visitados.existe(d -> d.equalsIgnoreCase(documento));
    }

    private void marcarVisitado(ListaEnlazada<String> visitados, String documento) {
        if (!estaVisitado(visitados, documento)) {
            visitados.agregar(documento);
        }
    }

    private EstadoDistancia buscarEstado(ListaEnlazada<EstadoDistancia> estados, String documento) {
        return estados.buscar(e -> e.documento.equalsIgnoreCase(documento));
    }

    private EstadoDistancia minimoNoVisitado(ListaEnlazada<EstadoDistancia> estados, ListaEnlazada<String> visitados) {
        EstadoDistancia minimo = null;
        for (int i = 0; i < estados.tamanio(); i++) {
            EstadoDistancia estado = estados.obtener(i);
            if (estaVisitado(visitados, estado.documento)) {
                continue;
            }
            if (minimo == null || estado.distancia < minimo.distancia) {
                minimo = estado;
            }
        }
        return minimo;
    }

    private static class EstadoDistancia {
        final String documento;
        int distancia;
        String anterior;

        EstadoDistancia(String documento, int distancia, String anterior) {
            this.documento = documento;
            this.distancia = distancia;
            this.anterior = anterior;
        }
    }
}
