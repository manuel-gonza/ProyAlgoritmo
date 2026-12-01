package triaje.servicio;

import triaje.estructuras.ArbolBinario;
import triaje.estructuras.Cola;
import triaje.estructuras.ColaPrioridad;
import triaje.estructuras.Pila;
import triaje.modelo.Paciente;
import triaje.modelo.Prioridad;

/** Reglas independientes de Swing, para poder probarlas sin abrir ventanas. */
public final class ServicioTriaje {
    private final Cola<Paciente> espera = new ColaPrioridad<>();
    private final Pila<Paciente> historial = new Pila<>();
    // El arbol usa DNI; la cola sigue comparando prioridad y turno.
    private final ArbolBinario<Paciente> registrados = new ArbolBinario<>(Paciente::getDni);
    private int siguienteTurno = 1;

    public Paciente registrar(String dni, String nombre, int edad, String motivo,
                              Prioridad prioridad) {
        Paciente paciente = new Paciente(siguienteTurno, dni, nombre, edad, motivo, prioridad);
        if (buscar(paciente.getDni()) != null) {
            throw new IllegalArgumentException("Este DNI ya está registrado en la sesión.");
        }
        registrados.insertar(paciente);
        espera.enqueue(paciente);
        siguienteTurno++;
        return paciente;
    }

    public Paciente atenderSiguiente() {
        Paciente paciente = espera.dequeue();
        if (paciente != null) { historial.push(paciente); }
        return paciente;
    }

    public Paciente deshacerUltimaAtencion() {
        Paciente paciente = historial.pop();
        if (paciente != null) { espera.enqueue(paciente); }
        return paciente;
    }

    public Paciente buscar(String dni) {
        if (dni == null || !dni.trim().matches("[0-9]{8}")) {
            throw new IllegalArgumentException("Ingrese un DNI de 8 dígitos.");
        }
        // Se conserva en el indice aunque pase al historial o vuelva a espera.
        return registrados.buscar(dni.trim());
    }

    public boolean estaEnEspera(Paciente paciente) {
        for (Paciente actual : espera) {
            if (actual.getTurno() == paciente.getTurno()) { return true; }
        }
        return false;
    }

    public Paciente getSiguiente() { return espera.peek(); }
    public int getCantidadEspera() { return espera.size(); }
    public int getCantidadAtendidos() { return historial.size(); }
    public int getCantidadRegistrados() { return espera.size() + historial.size(); }

    public Paciente[] getEspera() { return copiar(espera, espera.size()); }
    public Paciente[] getHistorial() { return copiar(historial, historial.size()); }

    /** InOrden entrega todos los pacientes por DNI ascendente. */
    public Paciente[] getRegistradosPorDni() {
        Paciente[] copia = new Paciente[getCantidadRegistrados()];
        final int[] posicion = {0};
        registrados.inOrden(paciente -> copia[posicion[0]++] = paciente);
        return copia;
    }

    private Paciente[] copiar(Iterable<Paciente> origen, int cantidad) {
        Paciente[] copia = new Paciente[cantidad];
        int i = 0;
        for (Paciente paciente : origen) { copia[i++] = paciente; }
        return copia;
    }

    /** Arreglo unidimensional: índice 0 corresponde a prioridad 1. */
    public int[] contarPorPrioridad() {
        int[] cantidades = new int[Prioridad.values().length];
        for (Paciente paciente : espera) {
            cantidades[paciente.getPrioridad().getNivel() - 1]++;
        }
        return cantidades;
    }

    public void cargarDemostracion() {
        if (getCantidadRegistrados() != 0) {
            throw new IllegalStateException("La demostración solo se carga en una sesión vacía.");
        }
        registrar("40000001", "Ana Demo", 25, "Caso de demostración A", Prioridad.NIVEL_3);
        registrar("20000002", "Luis Demo", 40, "Caso de demostración B", Prioridad.NIVEL_1);
        registrar("60000003", "Marta Demo", 32, "Caso de demostración C", Prioridad.NIVEL_2);
        registrar("10000004", "José Demo", 19, "Caso de demostración D", Prioridad.NIVEL_1);
        registrar("30000005", "Rosa Demo", 50, "Caso de demostración E", Prioridad.NIVEL_5);
    }
}
