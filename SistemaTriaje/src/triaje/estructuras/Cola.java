package triaje.estructuras;

/** TAD: define operaciones, sin exponer cómo se almacenan los elementos. */
public interface Cola<T> extends Iterable<T> {
    void enqueue(T dato);
    T dequeue();
    T peek();
    int size();
    boolean isEmpty();
}
