package triaje.estructuras;

/** Nodo interno; los usuarios de las estructuras no manipulan sus enlaces. */
final class Nodo<T> {
    final T valor;
    Nodo<T> sig;

    Nodo(T valor) { this.valor = valor; }
}
