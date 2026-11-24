package triaje;

import java.util.NoSuchElementException;
import triaje.estructuras.ColaPrioridad;
import triaje.estructuras.Pila;
import triaje.modelo.Paciente;
import triaje.modelo.Prioridad;
import triaje.servicio.ServicioTriaje;

/** Pruebas reproducibles sin JUnit ni descargas. Ejecutar con el target Ant test. */
public final class PruebasTriaje {
    private static int verificaciones;
    private PruebasTriaje() { }

    public static void main(String[] args) {
        probarEstructurasVacias();
        probarPrioridadesYDeshacer();
        probarValidaciones();
        probarBusquedaYCopias();
        probarTodosLosNiveles();
        System.out.println("OK: " + verificaciones + " verificaciones completadas.");
    }

    private static void comprobar(boolean condicion, String mensaje) {
        verificaciones++;
        if (!condicion) { throw new AssertionError(mensaje); }
    }

    private static void esperarError(Class<? extends RuntimeException> tipo, Runnable accion) {
        try { accion.run(); }
        catch (RuntimeException ex) {
            comprobar(tipo.isInstance(ex), "Tipo de error inesperado: " + ex);
            return;
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName());
    }

    private static void probarEstructurasVacias() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();
        comprobar(cola.isEmpty() && cola.size() == 0, "Cola nueva vacía");
        comprobar(cola.dequeue() == null && cola.peek() == null, "Cola vacía retorna null");
        esperarError(NoSuchElementException.class, () -> cola.iterator().next());
        esperarError(NullPointerException.class, () -> cola.enqueue(null));
        cola.enqueue(3); cola.enqueue(1); cola.enqueue(2); cola.enqueue(1);
        for (int esperado : new int[]{1, 1, 2, 3}) {
            comprobar(cola.dequeue() == esperado, "Orden de cola");
        }
        comprobar(cola.isEmpty() && cola.size() == 0, "Vaciar todos los nodos");
        cola.enqueue(9);
        comprobar(cola.dequeue() == 9 && cola.isEmpty(), "Reutilizar cola vacía");
        Pila<Integer> pila = new Pila<>();
        comprobar(pila.pop() == null && pila.peek() == null, "Pila vacía retorna null");
        pila.push(4); pila.push(7);
        comprobar(pila.peek() == 7 && pila.size() == 2, "Tope y tamaño");
        comprobar(pila.pop() == 7 && pila.pop() == 4 && pila.isEmpty(), "LIFO");
        esperarError(NoSuchElementException.class, () -> pila.iterator().next());
        ServicioTriaje servicio = new ServicioTriaje();
        comprobar(servicio.atenderSiguiente() == null, "Atender sin pacientes");
        comprobar(servicio.deshacerUltimaAtencion() == null, "Deshacer sin historial");
    }

    private static void probarPrioridadesYDeshacer() {
        ServicioTriaje servicio = new ServicioTriaje();
        servicio.cargarDemostracion();
        int[] orden = {2, 4, 3, 1, 5};
        Paciente[] espera = servicio.getEspera();
        for (int i = 0; i < orden.length; i++) {
            comprobar(espera[i].getTurno() == orden[i], "Prioridad y FIFO");
        }
        Paciente primero = servicio.atenderSiguiente();
        comprobar(primero.getTurno() == 2 && !servicio.estaEnEspera(primero), "Atender primero");
        servicio.registrar("90000009", "Nuevo", 30, "Demo", Prioridad.NIVEL_1);
        comprobar(servicio.deshacerUltimaAtencion() == primero, "Deshacer la última atención");
        comprobar(servicio.getSiguiente() == primero, "Conservar llegada tras deshacer");
        comprobar(servicio.getCantidadEspera() == 6 && servicio.getCantidadAtendidos() == 0, "Contadores tras deshacer");
        int[] nuevoOrden = {2, 4, 6, 3, 1, 5};
        for (int turno : nuevoOrden) {
            comprobar(servicio.atenderSiguiente().getTurno() == turno, "Orden con nuevo ingreso");
        }
        comprobar(servicio.getCantidadEspera() == 0 && servicio.getCantidadAtendidos() == 6, "Atender todos");
        comprobar(servicio.getHistorial()[0].getTurno() == 5, "Historial LIFO");
        comprobar(servicio.buscar("40000001").getTurno() == 1, "Buscar atendido");
        for (int i = nuevoOrden.length - 1; i >= 0; i--) {
            comprobar(servicio.deshacerUltimaAtencion().getTurno() == nuevoOrden[i], "Deshacer repetidamente");
        }
        comprobar(servicio.getCantidadEspera() == 6 && servicio.getCantidadAtendidos() == 0, "Restauración completa");
    }

    private static void probarValidaciones() {
        ServicioTriaje servicio = new ServicioTriaje();
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("abc", "Ana", 20, "Demo", Prioridad.NIVEL_2));
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("00000001", " ", 20, "Demo", Prioridad.NIVEL_2));
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("00000001", "Ana", -1, "Demo", Prioridad.NIVEL_2));
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("00000001", "Ana", 121, "Demo", Prioridad.NIVEL_2));
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("00000001", "Ana", 20, " ", Prioridad.NIVEL_2));
        esperarError(NullPointerException.class, () -> servicio.registrar("00000001", "Ana", 20, "Demo", null));
        comprobar(servicio.getCantidadRegistrados() == 0 && servicio.getCantidadEspera() == 0, "Errores sin mutar estado");
        Paciente p = servicio.registrar(" 00000001 ", " Ana ", 0, " Demo ", Prioridad.NIVEL_2);
        comprobar(p.getTurno() == 1 && p.getDni().equals("00000001"), "Turno y ceros iniciales");
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("00000001", "Otro", 30, "Demo", Prioridad.NIVEL_1));
        servicio.atenderSiguiente();
        esperarError(IllegalArgumentException.class, () -> servicio.registrar("00000001", "Otro", 30, "Demo", Prioridad.NIVEL_1));
        comprobar(servicio.getCantidadRegistrados() == 1 && servicio.getCantidadAtendidos() == 1, "Duplicado sin alterar estructuras");
        esperarError(IllegalArgumentException.class, () -> servicio.buscar("1"));
        comprobar(servicio.buscar("99999999") == null, "DNI inexistente");
        esperarError(IllegalStateException.class, servicio::cargarDemostracion);
    }

    private static void probarBusquedaYCopias() {
        ServicioTriaje servicio = new ServicioTriaje();
        servicio.cargarDemostracion();
        Paciente[] registro = servicio.getEspera();
        for (Paciente p : registro) {
            comprobar(servicio.buscar(p.getDni()) == p, "Búsqueda secuencial");
        }
        registro[0] = null;
        Paciente[] espera = servicio.getEspera();
        espera[0] = null;
        comprobar(servicio.getEspera()[0] != null && servicio.getSiguiente() != null, "Copias independientes");
        int[] cantidades = servicio.contarPorPrioridad();
        comprobar(cantidades[0] == 2 && cantidades[1] == 1 && cantidades[2] == 1
                && cantidades[3] == 0 && cantidades[4] == 1, "Conteo por prioridad");
    }

    private static void probarTodosLosNiveles() {
        ServicioTriaje servicio = new ServicioTriaje();
        for (int nivel = 5; nivel >= 1; nivel--) {
            servicio.registrar("0000000" + nivel, "Nivel " + nivel, 120, "Demo", Prioridad.values()[nivel - 1]);
        }
        for (int nivel = 1; nivel <= 5; nivel++) {
            comprobar(servicio.atenderSiguiente().getPrioridad().getNivel() == nivel, "Orden de los cinco niveles");
        }
    }
}
