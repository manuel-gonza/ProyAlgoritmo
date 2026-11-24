package triaje.estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Lista simplemente enlazada ordenada. No utiliza PriorityQueue. */
public final class ColaPrioridad<T extends Comparable<T>> implements Cola<T> {
    private Nodo<T> frente;
    private int cantidad;

    @Override
    public void enqueue(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        if (frente == null || dato.compareTo(frente.valor) < 0) {
            nuevo.sig = frente;
            frente = nuevo;
        } else {
            Nodo<T> actual = frente;
            // Avanza hasta encontrar el lugar de inserción, preservando los empates.
            while (actual.sig != null && actual.sig.valor.compareTo(dato) <= 0) {
                actual = actual.sig;
            }
            nuevo.sig = actual.sig;
            actual.sig = nuevo;
        }
        cantidad++;
    }

    @Override
    public T dequeue() {
        if (isEmpty()) { return null; }
        T dato = frente.valor;
        frente = frente.sig;
        cantidad--;
        return dato;
    }

    @Override
    public T peek() { return isEmpty() ? null : frente.valor; }
    @Override
    public int size() { return cantidad; }
    @Override
    public boolean isEmpty() { return frente == null; }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = frente;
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
