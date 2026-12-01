package triaje.estructuras;

/** Nodo de la PPT: dato y referencias a los dos hijos. Enlaces internos. */
final class NodoArbol<T> {
    final T dato;
    NodoArbol<T> izquierdo;
    NodoArbol<T> derecho;

    NodoArbol(T dato) {
        this.dato = dato;
        this.izquierdo = null;
        this.derecho = null;
    }

    boolean esHoja() {
        return izquierdo == null && derecho == null;
    }
}
