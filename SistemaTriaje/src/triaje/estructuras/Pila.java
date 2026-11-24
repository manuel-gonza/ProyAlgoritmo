package triaje.estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Historial LIFO mediante nodos propios: la última atención queda en el tope. */
public final class Pila<T> implements Iterable<T> {
    private Nodo<T> tope;
    private int cantidad;

    public void push(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        nuevo.sig = tope;
        tope = nuevo;
        cantidad++;
    }

    public T pop() {
        if (isEmpty()) { return null; }
        T dato = tope.valor;
        tope = tope.sig;
        cantidad--;
        return dato;
    }

    public T peek() { return isEmpty() ? null : tope.valor; }
    public boolean isEmpty() { return tope == null; }
    public int size() { return cantidad; }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = tope;
            @Override
            public boolean hasNext() { return actual != null; }
            @Override
            public T next() {
                if (!hasNext()) { throw new NoSuchElementException(); }
                T valor = actual.valor;
                actual = actual.sig;
                return valor;
            }
        };
    }
}
