package triaje;

import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import triaje.estructuras.ArbolBinario;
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
        probarArbolBinario();
        probarIndiceDePacientes();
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
            comprobar(servicio.buscar(p.getDni()) == p, "Busqueda por DNI en ABB");
        }
        registro[0] = null;
        Paciente[] espera = servicio.getEspera();
        espera[0] = null;
        comprobar(servicio.getEspera()[0] != null && servicio.getSiguiente() != null, "Copias independientes");
        int[] cantidades = servicio.contarPorPrioridad();
        comprobar(cantidades[0] == 2 && cantidades[1] == 1 && cantidades[2] == 1
                && cantidades[3] == 0 && cantidades[4] == 1, "Conteo por prioridad");
    }

    private static void probarArbolBinario() {
        ArbolBinario<String> arbol = new ArbolBinario<>(dato -> dato);
        comprobar(arbol.estaVacio() && arbol.buscar("40") == null, "Arbol vacio");
        comprobar(arbol.contarNodos() == 0 && arbol.contarHojas() == 0
                && arbol.calcularAltura() == 0, "Metricas de arbol vacio");
        List<String> recorrido = new ArrayList<>();
        arbol.preOrden(recorrido::add);
        arbol.inOrden(recorrido::add);
        arbol.postOrden(recorrido::add);
        comprobar(recorrido.isEmpty(), "Recorridos vacios");
        esperarError(NullPointerException.class, () -> arbol.insertar(null));
        esperarError(NullPointerException.class, () -> arbol.buscar(null));
        arbol.insertar("40");
        comprobar(arbol.contarNodos() == 1 && arbol.contarHojas() == 1
                && arbol.calcularAltura() == 1, "Arbol con una hoja");
        for (String clave : new String[]{"20", "60", "10", "30"}) { arbol.insertar(clave); }
        arbol.preOrden(recorrido::add);
        comprobar(recorrido.equals(Arrays.asList("40", "20", "10", "30", "60")), "PreOrden N-I-D");
        recorrido.clear();
        arbol.inOrden(recorrido::add);
        comprobar(recorrido.equals(Arrays.asList("10", "20", "30", "40", "60")), "InOrden I-N-D");
        recorrido.clear();
        arbol.postOrden(recorrido::add);
        comprobar(recorrido.equals(Arrays.asList("10", "30", "20", "60", "40")), "PostOrden I-D-N");
        comprobar(arbol.contarNodos() == 5 && arbol.contarHojas() == 3
                && arbol.calcularAltura() == 3, "Metricas de arbol ramificado");
        for (String clave : new String[]{"40", "20", "60", "10", "30"}) {
            comprobar(clave.equals(arbol.buscar(clave)), "Buscar raiz y ambas ramas");
        }
        comprobar(arbol.buscar("00") == null && arbol.buscar("25") == null
                && arbol.buscar("99") == null, "Claves ausentes en distintas ramas");
        esperarError(IllegalArgumentException.class, () -> arbol.insertar("20"));
        comprobar(arbol.contarNodos() == 5 && "30".equals(arbol.buscar("30")), "Duplicado no altera arbol");
        ArbolBinario<String> ordenado = new ArbolBinario<>(dato -> dato);
        for (int i = 0; i < 100; i++) { ordenado.insertar(String.format("%08d", i)); }
        comprobar(ordenado.calcularAltura() == 100 && ordenado.contarHojas() == 1,
                "Insercion ordenada produce arbol degenerado sin balanceo");
        comprobar("00000099".equals(ordenado.buscar("00000099")), "Busqueda en arbol degenerado");
    }

    private static void probarIndiceDePacientes() {
        ServicioTriaje servicio = new ServicioTriaje();
        comprobar(servicio.getRegistradosPorDni().length == 0, "Registro ordenado vacio");
        comprobar(servicio.buscar("00000000") == null, "Buscar DNI en servicio vacio");
        esperarError(IllegalArgumentException.class, () -> servicio.buscar(null));
        servicio.cargarDemostracion();
        String[] esperados = {"10000004", "20000002", "30000005", "40000001", "60000003"};
        Paciente[] ordenados = servicio.getRegistradosPorDni();
        for (int i = 0; i < esperados.length; i++) {
            comprobar(esperados[i].equals(ordenados[i].getDni()), "Tabla por DNI ascendente");
            comprobar(servicio.buscar(esperados[i]) == ordenados[i], "Indice guarda el mismo paciente");
        }
        ordenados[0] = null;
        comprobar(servicio.getRegistradosPorDni()[0] != null, "Copia ordenada independiente");
        Paciente atendido = servicio.atenderSiguiente();
        comprobar(atendido.getDni().equals("20000002"), "La cola conserva prioridad, no orden por DNI");
        comprobar(servicio.buscar(" 20000002 ") == atendido && !servicio.estaEnEspera(atendido),
                "Indice encuentra atendido y consulta estado correcto");
        esperarError(IllegalArgumentException.class,
                () -> servicio.registrar("20000002", "Duplicado", 20, "Demo", Prioridad.NIVEL_1));
        comprobar(servicio.getRegistradosPorDni().length == 5, "Duplicado no agrega nodo");
        comprobar(servicio.deshacerUltimaAtencion() == atendido
                && servicio.buscar(atendido.getDni()) == atendido && servicio.estaEnEspera(atendido),
                "Deshacer conserva indice y restaura estado");
        Paciente nuevo = servicio.registrar("00000001", "Nuevo", 20, "Demo", Prioridad.NIVEL_5);
        comprobar(nuevo.getTurno() == 6 && servicio.buscar(" 00000001 ") == nuevo,
                "Indice preserva ceros iniciales y turno tras duplicado");
        comprobar(servicio.getRegistradosPorDni()[0] == nuevo, "Nuevo minimo en recorrido InOrden");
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
