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
- Buscar DNI en espera y atendidos.
- Cargar cinco pacientes ficticios y consultar **Temas aplicados**.

Los datos se mantienen en memoria y se pierden al cerrar. Un DNI se registra una vez por sesión, aunque ya esté atendido. No se editan prioridades tras el registro. Atender mueve el registro al historial; no se modelan consultorios ni duración de consultas.

## Solo los temas necesarios del sílabo

Fuente: PDF adjunto de Algoritmos y estructuras de datos, unidades de páginas 1 y 2. Copia en referencias/Silabo_Algoritmos.pdf.

| Tema | Uso | Clase |
| --- | --- | --- |
| TAD (unidad 2) | Contrato de operaciones sin exponer nodos | Cola<T> |
| Lista simplemente enlazada (unidad 2) | Almacenar dinámicamente, insertar, retirar y recorrer | Nodo, ColaPrioridad |
| Búsqueda secuencial (unidad 2) | Buscar DNI en espera e historial | ServicioTriaje |
| Cola con prioridad (unidad 3) | Decidir quién se atiende primero | ColaPrioridad |
| Pila dinámica LIFO (unidad 3) | Historial y deshacer última atención | Pila |
| Arreglos, recorrido y copia (unidad 1) | Contadores y datos de las tablas | ServicioTriaje |

No se añaden árboles, AVL, matrices especiales ni listas dobles/circulares. Para pocos pacientes basta búsqueda secuencial. Los nodos son propios; no se utilizan PriorityQueue, Stack ni LinkedList para resolver el ejercicio.

## Organización y buenas prácticas

| Paquete | Responsabilidad |
| --- | --- |
| triaje.modelo | Datos inmutables, validación y prioridades |
| triaje.estructuras | TAD, nodos, cola y pila |
| triaje.servicio | Reglas y coordinación |
| triaje.vista | Formulario, tablas y eventos Swing |
| pvt.notariacorvetto.biblioteca | LE adaptada del archivo adjunto |

Se separan interfaz y lógica, se encapsulan atributos/nodos, se validan entradas y duplicados, se devuelven copias de arreglos. Swing inicia en su hilo de eventos con SwingUtilities.invokeLater. Las reglas se prueban sin ventanas. Las tablas no son editables ni reordenables por columna: conservan el orden real de atención.

referencias/LE_original.doc conserva el original. La adaptación mantiene el paquete, autor DJL y métodos públicos. Corrige acceso a null/cadena vacía en leerChar, reintentos numéricos recursivos y cancelación. leerString devuelve null al cancelar; las lecturas primitivas lanzan CancellationException. La búsqueda comprueba la cancelación.

Uso real de LE: leerString para buscar, mostrarError para validaciones, mostrarAdvertencia para DNI inexistente, mostrarResultado para resultados, mostrarInformacion para temas y mostrarPreguntaOpcion2 para confirmar deshacer/salir.

## Algoritmos para explicar

Paciente.compareTo compara primero nivel y luego turno. enqueue recorre hasta la posición correcta y conecta el nodo. dequeue devuelve el valor del frente y adelanta ese enlace; retorna null si está vacío.

Atender: espera.dequeue() y luego historial.push(paciente). Deshacer: historial.pop() y luego espera.enqueue(paciente). El turno original permite restaurar el orden aunque lleguen más pacientes.

Buscar recorre espera e historial comparando DNI. El DNI se guarda como cadena de ocho dígitos para conservar ceros iniciales.

## Complejidad

Sea n la cantidad en espera y r el total registrado.

| Operación | Tiempo |
| --- | --- |
| Insertar en cola | O(n) |
| Extraer/consultar frente, size, isEmpty | O(1) |
| Push, pop, peek | O(1) |
| Buscar DNI o validar duplicados | O(r) |
| Registrar con validación de duplicados | O(r) |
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
6. Pruebe DNI repetido y edad inválida; abra **Temas aplicados**.

## Pruebas

NetBeans > pestaña Archivos > clic derecho en build.xml > Ejecutar destino / Run Target > test. También `ant test` si Ant está en PATH. Sin JUnit ni necesidad de -ea.

Comprueban estructuras vacías, cinco niveles, FIFO, reutilización, deshacer repetido, ingreso entre atención y deshacer, duplicados en espera/atendidos, validaciones, búsquedas, contadores y copias independientes.

Verificación manual adicional: cancelar búsqueda, confirmar/rechazar deshacer, mensajes y confirmación al salir. Las pruebas automáticas no controlan diálogos.
