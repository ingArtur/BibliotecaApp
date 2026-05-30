package estructuras;

public class Pila<T> {

    private static class Nodo<T> {
        T dato;
        Nodo<T> siguiente;

        Nodo(T dato, Nodo<T> siguiente) {
            this.dato = dato;
            this.siguiente = siguiente;
        }
    }

    private Nodo<T> cima;
    private int tamanio;

    public Pila() {
    this.cima = null;
    this.tamanio = 0;
    }

    public void apilar(T dato) {
        cima = new Nodo<>(dato, cima);
        tamanio++;
    }

    public  T desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("No se puede desapilar: la pila está vacía.");
        }
        T dato = cima.dato;
        cima = cima.siguiente;
        tamanio--;
        return dato;
    }

    public T cima() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía.");
        }
        return cima.dato;
    }

    public boolean estaVacia() {return  cima == null; }

    public int tamanio() {return tamanio; }

    public void recorrer(java.util.function.Consumer<T> accion) {
        Nodo<T> actual = cima;
        while(actual != null) {
            accion.accept(actual.dato);
            actual = actual.siguiente;
        }
    }
}
