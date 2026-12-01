# Sistema de triaje por prioridad

Proyecto sencillo en Java Swing, enfocado en las estructuras necesarias. La prioridad se asigna manualmente; es una demostración académica, sin evaluación clínica.

## Ejecutar en Apache NetBeans

1. Abra **Archivo > Abrir proyecto** (Ctrl + Shift + O).
2. Seleccione **SistemaTriaje**, la carpeta que contiene build.xml, nbproject y src.
3. Clic derecho sobre **SistemaTriaje > Ejecutar**, o selecciónelo como proyecto principal y presione **F6**.
4. Si solicita la clase principal, seleccione **triaje.Main**.

Use JDK 11 o superior para compilar. Ant viene incluido en NetBeans. No se requiere Maven, base de datos ni descargar dependencias. LE está incluida como código fuente. El bytecode generado es compatible con Java 8 o superior.

**Limpiar y construir** genera dist/SistemaTriaje.jar. Después puede ejecutar ejecutar.bat o `java -jar dist/SistemaTriaje.jar` desde esta carpeta.

## Funciones y alcance

- Registrar DNI, nombre, edad, motivo y prioridad.
- Atender nivel 1 antes que 2, 3, 4 y 5; empates por turno de llegada.
- Mostrar cola, historial y contadores por nivel.
- Deshacer la última atención conservando turno y prioridad originales.
- Buscar DNI en espera y atendidos mediante un arbol binario de busqueda (ABB).
- Consultar todos los pacientes en la pestana **Registrados por DNI**, en orden ascendente mediante InOrden.
- Cargar cinco pacientes ficticios.

Los datos se mantienen en memoria y se pierden al cerrar. Un DNI se registra una vez por sesión, aunque ya esté atendido. No se editan prioridades tras el registro. Atender mueve el registro al historial; no se modelan consultorios ni duración de consultas.

## Solo los temas necesarios del sílabo

Fuente: PDF adjunto de Algoritmos y estructuras de datos, unidades de páginas 1 y 2. Copia en referencias/Silabo_Algoritmos.pdf.

| Tema | Uso | Clase |
| --- | --- | --- |
| TAD (unidad 2) | Contrato de operaciones sin exponer nodos | Cola<T> |
| Lista simplemente enlazada (unidad 2) | Almacenar dinámicamente, insertar, retirar y recorrer | Nodo, ColaPrioridad |
| Arbol binario de busqueda (unidad 4) | Buscar DNI y detectar duplicados | ArbolBinario, NodoArbol, ServicioTriaje |
| Recursion y recorridos de arboles | PreOrden, InOrden, PostOrden, contar nodos/hojas y calcular altura | ArbolBinario |
| Cola con prioridad (unidad 3) | Decidir quién se atiende primero | ColaPrioridad |
| Pila dinámica LIFO (unidad 3) | Historial y deshacer última atención | Pila |
| Arreglos, recorrido y copia (unidad 1) | Contadores y datos de las tablas | ServicioTriaje |

Se incorpora el arbol de la PPT **S13_Sesion25AED_Arboles_Generales_y_Binarios (1)**: nodo generico (lamina 14), raiz (15), recorridos (18, 20 y 22) y metricas recursivas (26). Para buscar por DNI se agrega la regla del ABB, tema anunciado para la siguiente sesion en la lamina 30. Los nodos son propios; no se utilizan TreeMap, PriorityQueue, Stack ni LinkedList para implementar las estructuras.

El ABB no es AVL y no se balancea automaticamente. La altura se mide en niveles como en el codigo de la lamina 26: vacio = 0 y un solo nodo = 1. Si se mide en aristas, un solo nodo tiene altura 0. Los nodos y la raiz se encapsulan para evitar cambios externos que rompan el orden. Consumer permite usar cada visita del recorrido para llenar una tabla en lugar de imprimir solamente en consola.

## Organización y buenas prácticas

| Paquete | Responsabilidad |
| --- | --- |
| triaje.modelo | Datos inmutables, validación y prioridades |
| triaje.estructuras | TAD, nodos, cola, pila y ABB |
| triaje.servicio | Reglas y coordinación |
| triaje.vista | Formulario, tablas y eventos Swing |
| triaje.biblioteca | LE adaptada del archivo adjunto |

Se separan interfaz y lógica, se encapsulan atributos/nodos, se validan entradas y duplicados, se devuelven copias de arreglos. Swing inicia en su hilo de eventos con SwingUtilities.invokeLater. Las reglas se prueban sin ventanas. Las tablas no son editables ni reordenables por columna: conservan el orden real de atención.

referencias/LE_original.doc conserva el original. La adaptación utiliza el paquete triaje.biblioteca y mantiene el autor DJL y los métodos públicos. Corrige acceso a null/cadena vacía en leerChar, reintentos numéricos recursivos y cancelación. leerString devuelve null al cancelar; las lecturas primitivas lanzan CancellationException. La búsqueda comprueba la cancelación.

Uso real de LE: leerString para buscar, mostrarError para validaciones, mostrarAdvertencia para DNI inexistente, mostrarResultado para resultados y mostrarPreguntaOpcion2 para confirmar deshacer/salir.

## Algoritmos para explicar

Paciente.compareTo compara primero nivel y luego turno. enqueue recorre hasta la posición correcta y conecta el nodo. dequeue devuelve el valor del frente y adelanta ese enlace; retorna null si está vacío.

Atender: espera.dequeue() y luego historial.push(paciente). Deshacer: historial.pop() y luego espera.enqueue(paciente). El turno original permite restaurar el orden aunque lleguen más pacientes.

Buscar comienza en la raiz del ABB y compara el DNI: menor a la izquierda, mayor a la derecha, igual devuelve el paciente. Llegar a null significa que no existe. El DNI se guarda como cadena de ocho digitos para conservar ceros iniciales; con la misma longitud, el orden lexicografico coincide con el numerico.

Al registrar se agrega la misma referencia de Paciente a la cola y al ABB. Atender y deshacer solo mueven pacientes entre cola e historial: permanecen en el ABB durante toda la sesion, por lo que siguen siendo localizables y no pueden registrarse dos veces. No se necesita eliminar nodos para estas operaciones. Paciente.compareTo sigue comparando prioridad y turno; el ABB obtiene su clave con Paciente::getDni.

La consulta estaEnEspera conserva su recorrido de la cola para mostrar el estado actual. Por eso buscar por DNI en el indice cuesta O(h), pero mostrar el resultado junto con su estado puede costar O(h + n). InOrden devuelve todos los registrados ordenados por DNI en una copia de arreglo; no cambia el orden de atencion.

## Complejidad

Sea n la cantidad en espera, r el total registrado y h la altura del ABB.

| Operación | Tiempo |
| --- | --- |
| Insertar en cola | O(n) |
| Extraer/consultar frente, size, isEmpty | O(1) |
| Push, pop, peek | O(1) |
| Buscar DNI o validar duplicados en ABB | O(h): O(log r) si esta equilibrado; O(r) en el peor caso |
| Registrar con validacion de duplicados | O(h + n), incluye insertar en la cola |
| Consultar estado estaEnEspera | O(n) |
| Recorridos y metricas del ABB | O(r) |
| Deshacer en el servicio | O(n) |
| Contar por nivel | O(n), arreglo de cinco posiciones |
| Actualizar las tablas | O(r) |

Atender cuesta O(1) en las estructuras; redibujar los datos después cuesta O(r). Memoria total O(r). No se modifica una estructura durante el recorrido de su iterador.

## Guion de exposición

1. Cargue demostración: Ana (nivel 3, turno 1), Luis (nivel 1, turno 2), Marta (nivel 2, turno 3), José (nivel 1, turno 4), Rosa (nivel 5, turno 5).
2. Observe **Luis → José → Marta → Ana → Rosa**. Luis antecede a José por llegada.
3. Atienda dos veces: José aparece sobre Luis en el historial (LIFO).
4. Deshaga: José vuelve a la cola con su turno original.
5. Busque 20000002: Luis atendido. Busque 10000004: José en espera.
6. Abra **Registrados por DNI**: Jose, Luis, Rosa, Ana, Marta. Es el resultado de InOrden, diferente del orden de atencion.
7. Busque un atendido, deshaga su atencion y vuelva a buscarlo. Su estado cambia y el indice conserva el mismo registro. Pruebe un DNI repetido y una edad invalida.

Con los cinco datos de demostracion, el ABB tiene 5 nodos, 3 hojas y altura de 3 niveles. PreOrden: 40000001, 20000002, 10000004, 30000005, 60000003. InOrden: 10000004, 20000002, 30000005, 40000001, 60000003. PostOrden: 10000004, 30000005, 20000002, 60000003, 40000001.

Los metodos recursivos usan O(h) de pila de llamadas. Una entrada muy grande y ordenada puede agotar esa pila en este ABB educativo; no se implementa balanceo.

## Pruebas

NetBeans > pestaña Archivos > clic derecho en build.xml > Ejecutar destino / Run Target > test. También `ant test` si Ant está en PATH. Sin JUnit ni necesidad de -ea.

Comprueban estructuras vacias, cinco niveles, FIFO, reutilizacion, deshacer repetido, ingreso entre atencion y deshacer, duplicados en espera/atendidos, validaciones, busquedas, contadores y copias independientes. Incluyen los tres recorridos, nodos/hojas/altura, arbol degenerado, claves ausentes y permanencia del paciente en el indice al atender/deshacer.

Verificación manual adicional: cancelar búsqueda, confirmar/rechazar deshacer, mensajes y confirmación al salir. Las pruebas automáticas no controlan diálogos.
