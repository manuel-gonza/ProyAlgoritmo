package triaje.estructuras;


final class NodoArbol<T> {
    final T dato;
    NodoArbol<T> izquierdo;
    NodoArbol<T> derecho;

    NodoArbol(T dato) {
        this.dato = dato;
        this.izquierdo = null;
        this.derecho = null;
    }

}
