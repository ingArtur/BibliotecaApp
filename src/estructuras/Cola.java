package estructuras;

public class Cola<T> {
    private  static class Nodo<T> {
        T dato;
        Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private Nodo<T> frente;
    private Nodo<T> finalCola;
    private int tamanio;

    public Cola() {
        this.frente = null;
        this.finalCola = null;
        this.tamanio = 0;
    }

    public void encolar(T dato) {
        Nodo<T> nuevo= new  Nodo<>(dato);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            finalCola.siguiente = nuevo;
        }
        finalCola = nuevo;
        tamanio++;
    }

    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("No se puede desencolar: la cola está vacia.");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            finalCola = null;
        }
        tamanio--;
        return dato;
    }

    public T frente() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacia. ");
        }
        return frente.dato;
    }

    public boolean estaVacia() {return frente == null; }

    public int tamanio() { return tamanio; }

    public void recorrer(java.util.function.Consumer<T> accion) {
        Nodo<T> actual = frente;
        while (actual != null) {
            accion.accept(actual.dato);
            actual = actual.siguiente;
        }
    }
}
