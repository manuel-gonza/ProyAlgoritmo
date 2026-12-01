package triaje.estructuras;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Arbol binario de busqueda con claves String unicas e inmutables.
 * Adapta los recorridos y metricas recursivas de la PPT de la sesion 25.
 * No se balancea: insertar y buscar cuestan O(h), hasta O(n).
 */
public final class ArbolBinario<T> {
    private NodoArbol<T> raiz;
    private final Function<T, String> obtenerClave;

    /** Indica que campo del dato se compara; para pacientes es su DNI. */
    public ArbolBinario(Function<T, String> obtenerClave) {
        this.obtenerClave = Objects.requireNonNull(obtenerClave);
        this.raiz = null;
    }

    public boolean estaVacio() { return raiz == null; }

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

    /** Sigue solo la rama que puede contener la clave. */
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

    // La accion reemplaza el System.out.print de la PPT para poder llenar una tabla.
    public void preOrden(Consumer<T> visitar) {
        preOrden(raiz, Objects.requireNonNull(visitar));
    }

    private void preOrden(NodoArbol<T> nodo, Consumer<T> visitar) {
        if (nodo != null) {
            visitar.accept(nodo.dato);
            preOrden(nodo.izquierdo, visitar);
            preOrden(nodo.derecho, visitar);
        }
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

    public void postOrden(Consumer<T> visitar) {
        postOrden(raiz, Objects.requireNonNull(visitar));
    }

    private void postOrden(NodoArbol<T> nodo, Consumer<T> visitar) {
        if (nodo != null) {
            postOrden(nodo.izquierdo, visitar);
            postOrden(nodo.derecho, visitar);
            visitar.accept(nodo.dato);
        }
    }

    public int contarNodos() { return contarNodos(raiz); }

    private int contarNodos(NodoArbol<T> nodo) {
        if (nodo == null) { return 0; }
        return 1 + contarNodos(nodo.izquierdo) + contarNodos(nodo.derecho);
    }

    /** Altura en niveles, como el codigo de la PPT: vacio = 0, hoja = 1. */
    public int calcularAltura() { return calcularAltura(raiz); }

    private int calcularAltura(NodoArbol<T> nodo) {
        if (nodo == null) { return 0; }
        return 1 + Math.max(calcularAltura(nodo.izquierdo), calcularAltura(nodo.derecho));
    }

    public int contarHojas() { return contarHojas(raiz); }

    private int contarHojas(NodoArbol<T> nodo) {
        if (nodo == null) { return 0; }
        if (nodo.esHoja()) { return 1; }
        return contarHojas(nodo.izquierdo) + contarHojas(nodo.derecho);
    }
}
