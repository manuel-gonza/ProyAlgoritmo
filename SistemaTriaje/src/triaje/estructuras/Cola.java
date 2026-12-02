    package triaje.estructuras;

public interface Cola<T> extends Iterable<T> {
    void enqueue(T dato);
    T dequeue();
    T peek();
    int size();
    boolean isEmpty();
}
