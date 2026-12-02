package triaje.estructuras;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;


public final class ArbolBinario<T> {
    private NodoArbol<T> raiz;
    private final Function<T, String> obtenerClave;

//Indica que campo del dato se compara; para pacientes es su DNI
    public ArbolBinario(Function<T, String> obtenerClave) {
        this.obtenerClave = Objects.requireNonNull(obtenerClave);
        this.raiz = null;
    }

    public void insertar(T dato) {
        Objects.requireNonNull(dato);
        String clave = Objects.requireNonNull(obtenerClave.apply(dato));
        raiz = insertar(raiz, dato, clave);
    }

    private NodoArbol<T> insertar(NodoArbol<T> actual, T dato, String clave) {
        if (actual == null) { return new NodoArbol<>(dato); }
        int comparacion = clave.compareTo(obtenerClave.apply(actual.dato));
        if (comparacion < 0) {
            actual.izquierdo = insertar(actual.izquierdo, dato, clave);
        } else if (comparacion > 0) {
            actual.derecho = insertar(actual.derecho, dato, clave);
        } else {
            throw new IllegalArgumentException("La clave ya esta registrada en el arbol.");
        }
        return actual;
    }

//Sigue solo la rama que puede contener la clave
    public T buscar(String clave) {
        Objects.requireNonNull(clave);
        NodoArbol<T> actual = raiz;
        while (actual != null) {
            int comparacion = clave.compareTo(obtenerClave.apply(actual.dato));
            if (comparacion == 0) { return actual.dato; }
            actual = comparacion < 0 ? actual.izquierdo : actual.derecho;
        }
        return null;
    }

    public void inOrden(Consumer<T> visitar) {
        inOrden(raiz, Objects.requireNonNull(visitar));
    }

    private void inOrden(NodoArbol<T> nodo, Consumer<T> visitar) {
        if (nodo != null) {
            inOrden(nodo.izquierdo, visitar);
            visitar.accept(nodo.dato);
            inOrden(nodo.derecho, visitar);
        }
    }

}
