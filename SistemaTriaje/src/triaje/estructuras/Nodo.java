package triaje.estructuras;


final class Nodo<T> {
    final T valor;
    Nodo<T> sig;

    Nodo(T valor) { this.valor = valor; }
}
