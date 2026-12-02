# Guía del código del Sistema de Triaje

Explicación basada en la versión actual de `SistemaTriaje`: cola con prioridad, pila de atenciones, árbol binario de búsqueda por DNI y biblioteca `triaje.biblioteca.LE`.

Esta guía permite estudiar el proyecto desde cero. Primero desarrolla una forma razonable de construir la solución; después explica sus clases, métodos, relaciones y sintaxis. Los ejemplos simplificados se identifican como tales. La explicación corresponde a un simulador académico: el usuario elige la prioridad; el programa no diagnostica ni calcula una clasificación clínica.

## 1. Entender el problema antes de escribir código

Imagina que debes organizar la recepción de pacientes. Empieza por describir las acciones que necesita la persona que usa el sistema.

| Necesidad | Decisión de diseño | Motivo |
| --- | --- | --- |
| Registrar los datos de alguien | Crear `Paciente` | Mantener juntos los datos que describen a una misma persona en esta sesión. |
| Usar cinco prioridades válidas | Crear el `enum Prioridad` | Evitar textos arbitrarios y niveles fuera del conjunto permitido. |
| Atender a quien tenga mayor prioridad | Crear `ColaPrioridad` | Mantener al siguiente paciente en el frente. |
| Respetar la llegada entre pacientes de igual prioridad | Asignar un turno creciente | Usar una regla de desempate estable, incluso después de deshacer. |
| Deshacer la última atención | Crear `Pila` | La operación que se revierte primero es la más reciente: LIFO. |
| Buscar por DNI | Crear un ABB | Separar el orden de búsqueda del orden de atención. |
| Coordinar las estructuras | Crear `ServicioTriaje` | Mantener las reglas del sistema en un lugar independiente de los botones. |
| Capturar y mostrar información | Crear `VentanaTriaje` | Separar la interfaz Swing de los algoritmos. |
| Mostrar mensajes y pedir un DNI | Utilizar `LE` | Reutilizar los métodos de lectura y escritura de la biblioteca proporcionada. |
| Arrancar el programa | Crear `Main` | Tener un punto de entrada que prepare y muestre la ventana. |
| Comprobar que las reglas funcionan | Crear `PruebasTriaje` | Detectar errores sin depender de abrir la interfaz. |

Una sola lista podría almacenar pacientes, pero no expresaría directamente las tres necesidades: decidir a quién atender, deshacer la última atención y localizar por DNI. Cada estructura ofrece un acceso distinto a los datos.

## 2. Un orden didáctico para construirlo

Estos pasos son una propuesta para reproducir el diseño y entender sus decisiones; no es necesario programar toda la interfaz desde el principio.

1. **Escribir las reglas.** Nivel 1 antes que nivel 2; a igual nivel, menor turno primero. Cada DNI se registra una vez por sesión. Un paciente está en espera o en el historial.
2. **Definir los datos.** Diseñar `Prioridad` y `Paciente`, sus constructores, getters y validaciones. Probar que un paciente inválido no se pueda crear.
3. **Definir cómo comparar pacientes.** Implementar `compareTo`: primero nivel, luego turno. La hora de llegada se muestra, pero el desempate usa el turno.
4. **Construir el nodo lineal.** Crear `Nodo<T>` con un valor y una referencia al siguiente. Sirve tanto a la cola como a la pila.
5. **Definir el contrato de la cola.** Crear `Cola<T>` con insertar, extraer, consultar, contar y comprobar si está vacía. Todavía no se decide aquí cómo conectar nodos.
6. **Implementar la cola con prioridad.** Resolver primero inserción en vacío, después inserción al inicio, en medio y al final. Verificar que `dequeue` siempre devuelve al primero.
7. **Implementar la pila.** Conectar y retirar por el tope. Probar que sale primero el último dato apilado.
8. **Crear el índice por DNI.** Construir `NodoArbol<T>` y `ArbolBinario<T>`. Insertar claves menores a la izquierda y mayores a la derecha; rechazar duplicados.
9. **Coordinar el flujo.** Crear `ServicioTriaje`: registrar agrega a cola y árbol; atender mueve de cola a pila; deshacer mueve de pila a cola.
10. **Probar sin ventanas.** Revisar prioridades, duplicados, búsquedas, estructuras vacías y deshacer repetido.
11. **Conectar Swing.** Los botones llaman al servicio y después actualizan las tablas. No deben implementar su propia cola ni su propio árbol.
12. **Preparar la exposición.** Usar cinco pacientes conocidos y anticipar qué debe aparecer después de cada acción.

## 3. Qué clases existen y cómo se relacionan

| Archivo | Tipo | Responsabilidad |
| --- | --- | --- |
| `src/triaje/Main.java` | Clase de inicio | Inicia Swing y muestra la ventana. |
| `src/triaje/modelo/Prioridad.java` | Enumeración | Representa los cinco niveles permitidos. |
| `src/triaje/modelo/Paciente.java` | Clase de datos | Valida y conserva los datos del paciente. Define su comparación para atención. |
| `src/triaje/estructuras/Cola.java` | Interfaz | Declara las operaciones que debe ofrecer una cola. |
| `src/triaje/estructuras/Nodo.java` | Clase interna al paquete | Almacena un dato y un enlace `sig`. |
| `src/triaje/estructuras/ColaPrioridad.java` | Clase de estructura | Implementa la cola mediante una lista enlazada ordenada. |
| `src/triaje/estructuras/Pila.java` | Clase de estructura | Implementa el historial LIFO mediante nodos. |
| `src/triaje/estructuras/NodoArbol.java` | Clase interna al paquete | Almacena un dato y enlaces a dos hijos. |
| `src/triaje/estructuras/ArbolBinario.java` | Clase de estructura | Implementa un ABB con claves de texto y recorridos recursivos. |
| `src/triaje/servicio/ServicioTriaje.java` | Clase de coordinación | Aplica las reglas sobre las tres estructuras. |
| `src/triaje/vista/VentanaTriaje.java` | Clase de interfaz | Captura entradas, procesa eventos y muestra resultados. |
| `src/triaje/biblioteca/LE.java` | Clase de utilidades | Ofrece diálogos estáticos de entrada y salida. |
| `test/triaje/PruebasTriaje.java` | Clase de pruebas | Comprueba comportamientos mediante verificaciones. |

### 3.1 Relaciones expresadas en Java

| Relación real | Ejemplo | Significado |
| --- | --- | --- |
| Herencia de clase | `VentanaTriaje extends JFrame` | La ventana es una especialización de `JFrame`. Hereda operaciones como `setSize`. |
| Implementación de interfaz | `ColaPrioridad implements Cola` | La clase cumple las operaciones declaradas por `Cola`. |
| Herencia de interfaz | `Cola<T> extends Iterable<T>` | El contrato de cola incluye poder obtener un iterador. |
| Capacidad de comparación | `Paciente implements Comparable<Paciente>` | Cada paciente sabe compararse con otro para decidir el orden de atención. |
| Pertenencia de objetos | `VentanaTriaje` tiene un `ServicioTriaje` | La ventana guarda una referencia a su servicio. No hereda del servicio. |
| Coordinación | `ServicioTriaje` tiene cola, pila y árbol | Cada instancia del servicio organiza sus propios registros. |
| Enlace recursivo | `NodoArbol` tiene hijos `NodoArbol` | La misma clase permite representar todos los niveles del árbol. |
| Dependencia de utilidad | `VentanaTriaje` llama a `LE` | Utiliza sus métodos estáticos sin crear un objeto `LE`. |

No todas las relaciones son herencia. «Tiene una cola» es distinto de «es una cola». El servicio tiene estructuras; la ventana tiene un servicio.

### 3.2 Diagrama de coordinación

```mermaid
flowchart TD
    M[Main] --> V[VentanaTriaje]
    V --> S[ServicioTriaje]
    V --> L[LE]
    S --> C[ColaPrioridad]
    S --> P[Pila]
    S --> A[ArbolBinario]
    C --> D[Paciente]
    P --> D
    A --> D
```

Las flechas representan uso o referencias, no herencia. Las tres estructuras pueden referirse a objetos `Paciente`. La cola y la pila usan nodos distintos, aunque sus valores puedan apuntar al mismo paciente.

### 3.3 Un paciente, varias referencias

Al registrar a Ana se ejecuta `new Paciente(...)` una vez. Luego la cola y el árbol reciben esa misma referencia. No se crean dos pacientes idénticos.

Al atenderla, `dequeue` devuelve la referencia que había en la cola y `push` la guarda en un nuevo nodo de pila. El árbol conserva su referencia. Desconectar un nodo no destruye automáticamente al paciente: sigue siendo accesible desde otras estructuras. Java gestiona la memoria de los objetos que dejan de ser alcanzables.

Reglas que el servicio mantiene durante el uso normal:

- Todo registrado aparece una vez en el árbol.
- Todo registrado está en la cola o en el historial, no en ambos al mismo tiempo.
- La cantidad registrada es `espera.size() + historial.size()`.
- Atender y deshacer no cambian el DNI, la prioridad ni el turno.
- En este diseño no existe un atributo `estado` en `Paciente`: se deduce consultando si está en la cola.

## 4. Prioridad: representar un conjunto limitado

```java
public enum Prioridad {
    NIVEL_1(1, "Muy alta"), NIVEL_2(2, "Alta"), NIVEL_3(3, "Media"),
    NIVEL_4(4, "Baja"), NIVEL_5(5, "Muy baja");
```

`enum` define un conjunto fijo de constantes. Cada constante tiene un número y una descripción. Así se evita que otra parte del programa escriba libremente «urgente», «URGENTE» o un nivel 8 que el sistema no reconoce.

| Método | Qué hace | Por qué existe |
| --- | --- | --- |
| `Prioridad(int nivel, String descripcion)` | Inicializa los datos de cada constante. | Asociar el código de ordenación con un texto comprensible. |
| `getNivel()` | Devuelve el número del nivel. | Comparar prioridades y elegir la posición de los contadores. |
| `toString()` | Devuelve, por ejemplo, `1 - Muy alta`. | Mostrar algo útil en el combo, las tablas y los mensajes. |
| `values()` | Java lo genera para devolver las constantes en un arreglo. | Llenar el combo de prioridades y dimensionar los contadores. No fue escrito manualmente. |

El número menor representa mayor prioridad. Por eso el nivel 1 se coloca antes del nivel 5.

## 5. Paciente: datos válidos que conservan su identidad

### 5.1 Atributos

| Atributo | Tipo | Motivo |
| --- | --- | --- |
| `turno` | `int` | Identifica el orden de registro y resuelve empates. |
| `dni` | `String` | Conserva ceros iniciales, por ejemplo `00000001`. |
| `nombre` | `String` | Identifica visualmente al paciente. |
| `edad` | `int` | La interfaz solicita años enteros entre 0 y 120. |
| `motivo` | `String` | Conserva lo indicado en el registro. |
| `prioridad` | `Prioridad` | Restringe el dato a los niveles del enum. |
| `llegada` | `LocalTime` | Registra la hora para mostrarla al usuario. |

Los campos son `private final`: no se accede a ellos directamente desde otras clases y se asignan una sola vez. No hay setters. Esto impide cambiar un DNI que ya determina una posición en el árbol o una prioridad que ya determina una posición en la cola.

`final` por sí solo no hace inmutable a cualquier objeto. Aquí la inmutabilidad se apoya también en los tipos de los campos, la ausencia de setters y el diseño de la clase.

### 5.2 Constructor y validaciones

El constructor recibe los datos que necesita un paciente. Comprueba turno positivo, DNI de ocho dígitos, nombre no vacío de hasta 80 caracteres, edad entre 0 y 120, motivo no vacío de hasta 160 caracteres y prioridad no nula.

```java
if (dni == null || !dni.trim().matches("[0-9]{8}")) {
    throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos.");
}
```

Se lee así:

1. Si no se recibió una referencia a texto (`dni == null`), hay un error.
2. Si sí se recibió texto, `trim()` elimina espacios de los extremos.
3. `matches("[0-9]{8}")` comprueba ocho caracteres entre 0 y 9.
4. `!` invierte el resultado: «no cumple».
5. `throw new ...` interrumpe la creación normal y comunica el problema.

`||` tiene cortocircuito: si el DNI es `null`, no ejecuta `dni.trim()`. Así se evita intentar llamar a un método sobre una referencia nula. La misma idea se usa para nombre y motivo.

```java
this.dni = dni.trim();
```

`this.dni` es el campo del objeto; `dni` es el parámetro recibido. Se guarda la versión sin espacios externos. La hora se obtiene con `LocalTime.now()`.

### 5.3 Getters, presentación y comparación

| Método | Retorno | Motivo |
| --- | --- | --- |
| `getTurno`, `getDni`, `getNombre`, `getEdad`, `getMotivo`, `getPrioridad` | Valor del campo correspondiente. | Permitir lectura controlada sin exponer campos ni ofrecer escritura. |
| `getHoraLlegada()` | Texto con formato `HH:mm:ss`. | Preparar la hora para las tablas y mensajes. |
| `compareTo(Paciente otro)` | Entero negativo, cero o positivo. | Decidir quién debe quedar antes en la cola. |
| `toString()` | Resumen textual con saltos de línea. | Mostrar los datos al buscar sin construir el mismo mensaje en varias partes. |

El código de comparación es:

```java
int diferencia = Integer.compare(prioridad.getNivel(), otro.prioridad.getNivel());
return diferencia != 0 ? diferencia : Integer.compare(turno, otro.turno);
```

Primero compara niveles. Si son distintos, esa comparación decide. Si son iguales, compara turnos. El resultado no tiene que ser exactamente -1 o 1 para cualquier `compareTo`: lo que importa es si es menor que cero, igual o mayor.

Por ejemplo, Luis (nivel 1, turno 2) va antes que José (nivel 1, turno 4). Ambos van antes que Ana (nivel 3, turno 1), aunque Ana se registró primero. FIFO se aplica entre prioridades iguales.

El árbol no usa este `compareTo` del paciente: compara el texto de su DNI. Son dos criterios distintos y deliberados.

## 6. Nodo y Cola: almacenamiento frente a contrato

### 6.1 Nodo lineal

```java
final class Nodo<T> {
    final T valor;
    Nodo<T> sig;
    Nodo(T valor) { this.valor = valor; }
}
```

`T` representa el tipo del dato. Con `Nodo<Paciente>`, `valor` es una referencia a un paciente; con `Nodo<Integer>`, representa un entero envuelto en un objeto `Integer`.

`sig` conecta con el siguiente nodo y vale `null` si no lo hay. No se inicializa expresamente en este constructor porque los campos de tipo referencia comienzan en `null` por defecto. Eso no significa que las variables locales puedan usarse sin inicializarse.

La clase no es `public`: tiene acceso de paquete. Las estructuras pueden usarla, pero la vista no debería manipular sus enlaces. `final class` impide crear subclases. `final T valor` impide cambiar la referencia guardada, mientras que `sig` puede cambiar para conectar o desconectar nodos.

### 6.2 Cola como TAD

```java
public interface Cola<T> extends Iterable<T> {
    void enqueue(T dato);
    T dequeue();
    T peek();
    int size();
    boolean isEmpty();
}
```

Esta interfaz declara qué operaciones están disponibles. No contiene los campos `frente` o `cantidad`, ni el algoritmo de inserción. En estas declaraciones, los métodos son implícitamente públicos y abstractos, aunque las palabras `public abstract` no estén escritas.

El motivo de cada operación:

- `enqueue`: admitir un nuevo elemento.
- `dequeue`: obtener y retirar al próximo elemento.
- `peek`: consultar al próximo sin retirarlo, necesario para el texto «Siguiente».
- `size`: conocer la cantidad sin recorrer toda la estructura.
- `isEmpty`: expresar claramente si no hay elementos.
- `iterator`, heredado de `Iterable`: permitir recorridos con `for-each`.

En el servicio se escribe `Cola<Paciente> espera = new ColaPrioridad<>();`: la variable se declara por el contrato y el objeto concreto aporta la implementación. Esto es polimorfismo. Otra implementación tendría que conservar las reglas de prioridad para poder sustituirla correctamente en este sistema.

## 7. ColaPrioridad: por qué cada conexión se hace en ese orden

`ColaPrioridad<T extends Comparable<T>>` acepta datos que se pueden comparar. `implements Cola<T>` obliga a cumplir el contrato. Sus campos son `frente`, referencia al primer nodo, y `cantidad`, número de elementos.

### 7.1 enqueue: insertar en el lugar correcto

Recibe `T dato` porque se necesita el valor que se agregará. Retorna `void` porque su resultado es modificar la cola; el llamador ya posee el dato.

```java
Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
```

`requireNonNull` rechaza un dato nulo. Esto permite usar `null` como resultado de una extracción vacía sin confundirlo con un elemento válido almacenado.

Si la cola está vacía o el nuevo dato debe ir antes del frente:

```java
nuevo.sig = frente;
frente = nuevo;
```

Primero se conserva el enlace al antiguo frente y luego se cambia el punto de entrada. En vacío, `nuevo.sig` queda en `null`.

En los demás casos:

```java
Nodo<T> actual = frente;
while (actual.sig != null && actual.sig.valor.compareTo(dato) <= 0) {
    actual = actual.sig;
}
nuevo.sig = actual.sig;
actual.sig = nuevo;
```

`actual` avanza hasta el nodo que quedará justo antes del nuevo. Se examina `actual.sig` porque la inserción ocurrirá después de `actual`. El `&&` evita acceder a `.valor` si no existe un siguiente nodo.

Ejemplo: hay pacientes de niveles 1 y 3 y llega uno de nivel 2. `actual` queda en el nivel 1. Primero `nuevo.sig` apunta al nivel 3; luego el nodo de nivel 1 apunta al nuevo de nivel 2. Si se cambia el primer enlace sin guardar el resto, se puede perder la continuación o crear un enlace incorrecto.

El `<= 0` avanza también por datos considerados iguales por la comparación, preservando su orden relativo. En pacientes el turno resuelve los empates de prioridad. Al finalizar, `cantidad++` suma uno.

### 7.2 dequeue: extraer el próximo paciente

```java
if (isEmpty()) { return null; }
T dato = frente.valor;
frente = frente.sig;
cantidad--;
return dato;
```

1. Si no hay frente, no existe un dato que devolver.
2. Guarda el dato del frente antes de cambiarlo.
3. Adelanta el frente al siguiente nodo.
4. Resta uno al contador.
5. Devuelve el dato retirado para que el servicio pueda apilarlo en el historial.

Aquí se devuelve `T`, no `Nodo<T>`. La estructura oculta los nodos y entrega el paciente. No necesita un atributo `fin`: la siguiente extracción siempre ocurre por el frente y la inserción busca su posición por prioridad.

### 7.3 Consultas e iteración

`peek()` devuelve `null` en vacío o el dato del frente; no cambia enlaces ni cantidad. `size()` devuelve el contador. `isEmpty()` evalúa `frente == null`.

`iterator()` devuelve un objeto que comienza en el frente. `hasNext()` informa si su referencia `actual` no es nula. `next()` guarda el valor, avanza su propia referencia y devuelve el valor.

El iterador no extrae pacientes: avanza una referencia local al recorrido. Si se llama a `next()` sin elementos restantes, lanza `NoSuchElementException`, como establece el comportamiento esperado de un iterador. Este caso es diferente de `dequeue()` vacío, que aquí devuelve `null`.

La construcción `new Iterator<T>() { ... }` es una clase anónima: define allí mismo los métodos del objeto. No hay un archivo separado para ella.

## 8. Pila: conservar y deshacer la última atención

Tiene un `tope` y un contador `cantidad`. Se usan nodos lineales, pero las reglas de acceso son LIFO.

### 8.1 push

```java
Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
nuevo.sig = tope;
tope = nuevo;
cantidad++;
```

Recibe el dato atendido. El nuevo nodo apunta al antiguo tope y después pasa a ser el nuevo tope. Se implementa así para que la última atención quede accesible de inmediato, sin recorrer el historial.

### 8.2 pop

```java
if (isEmpty()) { return null; }
T dato = tope.valor;
tope = tope.sig;
cantidad--;
return dato;
```

Guarda y retira el último atendido. El servicio necesita el retorno para devolverlo a la cola. Si se atendió primero a Luis y luego a José, `pop()` devuelve a José.

`peek()` permite consultar el tope sin retirarlo; `size()` sirve al contador de atendidos; `isEmpty()` compara el tope con `null`. `iterator()` permite llenar la tabla desde el último atendido hacia el primero. `hasNext()` y `next()` funcionan como en la cola, empezando desde `tope`.

Las operaciones básicas están completas aunque algunas, como `peek()` de la pila, se utilicen principalmente en las pruebas. La interfaz del usuario deshace mediante `pop()`.

## 9. NodoArbol y ArbolBinario: búsqueda por DNI

### 9.1 Por qué se necesita otro nodo

`NodoArbol<T>` tiene `dato`, `izquierdo` y `derecho`. Un nodo lineal tiene un solo enlace siguiente; el árbol necesita distinguir dos posibles ramas. Por eso no se reutiliza `Nodo<T>` modificando su significado.

El constructor guarda el dato e inicializa ambos hijos en `null`. El nodo solo conserva estos datos y enlaces, necesarios para insertar, buscar y recorrer en orden.

### 9.2 Por qué el árbol recibe una función

```java
private final Function<T, String> obtenerClave;
```

El árbol necesita saber qué texto debe comparar para ordenar cada dato. `Function<T, String>` representa una función que recibe un dato de tipo `T` y produce un `String`. Su método `apply(dato)` obtiene ese texto.

En el servicio:

```java
private final ArbolBinario<Paciente> registrados =
        new ArbolBinario<>(Paciente::getDni);
```

`Paciente::getDni` indica cómo extraer la clave. Equivale, en este contexto, a `paciente -> paciente.getDni()`. Así el árbol sigue siendo genérico y no depende directamente de la clase `Paciente`.

Se podría hacer una clase de árbol exclusiva para pacientes y llamar directamente a `getDni`. La función se eligió para conservar la generalidad de `<T>`, a costa de introducir sintaxis más avanzada. No es una exigencia de todo árbol binario.

### 9.3 Constructor

El constructor recibe `obtenerClave` porque el árbol no puede inventar qué campo ordena los datos. Comprueba que la función no sea nula e inicia `raiz = null`. La búsqueda y el recorrido manejan directamente el caso de una raíz nula.

### 9.4 insertar público: iniciar la operación

```java
public void insertar(T dato) {
    Objects.requireNonNull(dato);
    String clave = Objects.requireNonNull(obtenerClave.apply(dato));
    raiz = insertar(raiz, dato, clave);
}
```

El llamador solamente entrega un dato. El método comprueba que el dato y la clave existan, obtiene la clave una vez e inicia el proceso desde la raíz. Asigna el retorno a `raiz` porque el primer registro crea la raíz de un árbol vacío.

### 9.5 insertar privado: resolver un subárbol

```java
private NodoArbol<T> insertar(NodoArbol<T> actual, T dato, String clave)
```

| Parámetro | Significado | Por qué se recibe |
| --- | --- | --- |
| `actual` | Raíz del subárbol que se está examinando. | En cada llamada cambia la parte del árbol donde se busca el sitio. |
| `dato` | Objeto que se desea almacenar. | Debe guardarse cuando se encuentre un enlace vacío. |
| `clave` | Texto usado para ordenar el nuevo objeto. | Compararlo con los nodos visitados sin volver a extraerlo del nuevo dato. |

Su retorno es `NodoArbol<T>` porque devuelve la raíz del subárbol actualizado. No devuelve el paciente recién insertado.

```java
if (actual == null) { return new NodoArbol<>(dato); }
```

Este es el caso base: se llegó a un espacio disponible. Se crea el nodo y se devuelve al método que hizo la llamada.

```java
int comparacion = clave.compareTo(obtenerClave.apply(actual.dato));
if (comparacion < 0) {
    actual.izquierdo = insertar(actual.izquierdo, dato, clave);
} else if (comparacion > 0) {
    actual.derecho = insertar(actual.derecho, dato, clave);
} else {
    throw new IllegalArgumentException("La clave ya esta registrada en el arbol.");
}
return actual;
```

Se desciende a la izquierda o a la derecha según la comparación. La asignación del retorno conecta el nuevo nodo con su padre. `return actual` conserva el nodo que ya era raíz de ese subárbol, con sus enlaces actualizados. No mueve cada nuevo dato hasta la raíz global.

Ejemplo abreviado: la raíz tiene clave 40 y se inserta 20. La llamada con 40 solicita insertar en su hijo izquierdo, que está vacío. Esa llamada crea y devuelve 20. La anterior lo asigna a `40.izquierdo` y devuelve 40. La raíz del árbol sigue siendo 40.

Los dos métodos `insertar` tienen el mismo nombre y distintos parámetros: esto es **sobrecarga**. El público facilita el uso; el privado maneja la recursión. `@Override`, usado en otras clases, se refiere a **sobrescritura**, que es otro concepto.

### 9.6 buscar: seguir una sola rama

Recibe una clave `String`, porque para buscar solo hace falta el DNI; no sería razonable obligar al usuario a crear un paciente ficticio con nombre y edad.

```java
NodoArbol<T> actual = raiz;
while (actual != null) {
    int comparacion = clave.compareTo(obtenerClave.apply(actual.dato));
    if (comparacion == 0) { return actual.dato; }
    actual = comparacion < 0 ? actual.izquierdo : actual.derecho;
}
return null;
```

Si encuentra igualdad, devuelve el objeto almacenado. Si llega a un enlace vacío, devuelve `null`. Esta búsqueda es iterativa: no se llama a sí misma. La inserción y los recorridos sí usan recursión.

En el proyecto todos los DNI válidos tienen ocho dígitos. Por eso compararlos como texto produce el mismo orden que comparar su valor numérico, conservando ceros iniciales. Esta equivalencia no vale para cadenas de longitudes distintas: por ejemplo, el orden textual de `"10"` y `"2"` no es su orden numérico.

### 9.7 InOrden y Consumer

Recorrer significa visitar todos los nodos; buscar significa intentar encontrar una clave y puede terminar antes. No son la misma operación.

| Método | Orden | Motivo de incluirlo |
| --- | --- | --- |
| `inOrden` | Izquierda, nodo, derecha. | Obtener los pacientes ordenados por DNI; se usa en la pestaña de registrados. |

InOrden tiene una entrada pública que empieza en `raiz` y un método privado recursivo que recibe el nodo actual y la acción de visita. Si el nodo es `null`, no hace nada y regresa. Primero recorre el hijo izquierdo, después procesa el dato actual y finalmente recorre el hijo derecho.

`Consumer<T>` representa una acción que recibe un dato y no devuelve resultado. `visitar.accept(nodo.dato)` ejecuta esa acción. La PPT imprimía el dato; aquí se permite decidir qué hacer con él: guardarlo en un arreglo, imprimirlo o recogerlo en una prueba.

### 9.8 Operaciones conservadas

El árbol ofrece insertar, buscar e InOrden, porque son las operaciones usadas por la aplicación. Se retiraron los recorridos y las métricas que solo se invocaban en pruebas. Tampoco hay eliminación de nodos ni balanceo: atender conserva al paciente en el índice.

### 9.9 El árbol de la demostración

```mermaid
flowchart TD
    A["Ana: 40000001"] -->|menor| L["Luis: 20000002"]
    A -->|mayor| M["Marta: 60000003"]
    L -->|menor| J["José: 10000004"]
    L -->|mayor| R["Rosa: 30000005"]
```

| Recorrido | Resultado |
| --- | --- |
| InOrden | José, Luis, Rosa, Ana, Marta. |

Tiene cinco nodos, tres hojas (José, Rosa y Marta) y tres niveles. Para encontrar a Rosa se compara con Ana, se baja a Luis y después se va a la derecha. No hace falta visitar a José ni a Marta.

## 10. ServicioTriaje: donde se conectan las reglas

La clase no conoce `JButton`, `JTable` ni ventanas. Esto permite usar las mismas operaciones desde Swing o desde pruebas. Sus tres estructuras son privadas para que otras clases no puedan saltarse las reglas de registro y movimiento.

### 10.1 registrar

Recibe DNI, nombre, edad, motivo y prioridad. No recibe turno: el servicio lo asigna para impedir que el usuario decida el orden de llegada.

1. Crea un `Paciente` con `siguienteTurno`. El constructor valida los datos.
2. Busca el DNI en el árbol para detectar un registro previo, incluso si ya fue atendido.
3. Si ya existe, lanza `IllegalArgumentException`.
4. Inserta la referencia del paciente en el árbol.
5. Agrega esa misma referencia a la cola con prioridad.
6. Incrementa `siguienteTurno` al terminar el registro normal.
7. Devuelve el paciente para que la vista muestre su nombre y turno.

Los errores de validación y duplicado se comprueban antes de modificar las estructuras. Así un registro rechazado por esos motivos no consume turno. Esto no constituye un mecanismo de transacciones para fallos de memoria u otros errores extraordinarios.

### 10.2 atenderSiguiente

No recibe un paciente porque debe atender exactamente al que está en el frente, no a cualquiera elegido fuera de la regla.

```java
Paciente paciente = espera.dequeue();
if (paciente != null) { historial.push(paciente); }
return paciente;
```

Extrae el próximo y lo apila. Si no había nadie, devuelve `null` para que la vista pueda informar. El árbol no cambia: el registro sigue existiendo.

### 10.3 deshacerUltimaAtencion

```java
Paciente paciente = historial.pop();
if (paciente != null) { espera.enqueue(paciente); }
return paciente;
```

Tampoco necesita parámetros: la pila identifica cuál fue la última atención. La reinserción usa la prioridad y el turno originales, así que el paciente recupera su posición relativa correcta. No se lo coloca arbitrariamente al final ni se crea otro turno.

### 10.4 buscar

Valida que el texto recibido tenga ocho dígitos después de `trim()` y llama a `registrados.buscar(dni.trim())`. Devuelve `Paciente` o `null`. Se valida aquí además del constructor porque una búsqueda puede recibirse sin crear un paciente nuevo.

### 10.5 estaEnEspera

Recibe un paciente ya obtenido y recorre la cola comparando turnos. Si lo encuentra, devuelve `true`; si termina sin encontrarlo, devuelve `false`.

Su motivo es permitir que el mensaje de búsqueda muestre «En espera» o «Atendido». La búsqueda por DNI usa ABB, pero esta comprobación de estado sigue siendo secuencial. El método supone que recibe un paciente válido de esta sesión; no valida una referencia nula ni registros de servicios externos.

### 10.6 Consultas de cantidades y siguiente paciente

| Método | Qué devuelve | Por qué se necesita |
| --- | --- | --- |
| `getSiguiente()` | `espera.peek()`. | Mostrar quién será atendido sin retirarlo. |
| `getCantidadEspera()` | Tamaño de la cola. | Resumen y control de la interfaz. |
| `getCantidadAtendidos()` | Tamaño de la pila. | Resumen y habilitación de deshacer. |
| `getCantidadRegistrados()` | Suma de espera e historial. | Total de sesión sin contar dos veces las referencias del árbol. |

### 10.7 getEspera, getHistorial y copiar

`getEspera()` y `getHistorial()` producen arreglos mediante `copiar(Iterable<Paciente> origen, int cantidad)`.

`origen` indica qué estructura recorrer; `cantidad` permite crear un arreglo del tamaño necesario. `Iterable` hace posible usar un mismo método con cola y pila. Retorna `Paciente[]` para que la interfaz tenga una secuencia fácil de mostrar sin tocar los enlaces.

La copia es del **arreglo de referencias**, no una clonación de cada paciente. Poner una posición del arreglo en `null` no elimina al paciente de la cola. Compartir los objetos es apropiado aquí porque `Paciente` no ofrece métodos para modificar sus datos.

### 10.8 getRegistradosPorDni y el arreglo posicion

```java
Paciente[] copia = new Paciente[getCantidadRegistrados()];
final int[] posicion = {0};
registrados.inOrden(paciente -> copia[posicion[0]++] = paciente);
return copia;
```

Se crea espacio para todos los pacientes y el árbol los visita de menor a mayor DNI. Cada visita guarda una referencia en la siguiente posición.

`posicion[0]++` usa el índice actual y luego lo incrementa. Primero se llena `copia[0]`, luego `copia[1]` y así sucesivamente.

Una lambda solo puede capturar variables locales finales o efectivamente finales. Un `int i` local modificado con `i++` dentro de la lambda no cumple esa condición. Se usa un arreglo cuya referencia es `final`: esa referencia no cambia, pero su elemento `posicion[0]` sí puede cambiar. Es una solución breve para comunicar el índice entre visitas, no una propiedad especial de los árboles.

### 10.9 contarPorPrioridad

Crea un arreglo de cinco enteros, inicialmente todos en cero. Recorre la cola y aumenta la posición `nivel - 1`. El nivel 1 usa el índice 0; el nivel 5 usa el índice 4.

Cuenta únicamente a quienes esperan. Por eso después de atender a alguien disminuye el contador de su nivel, aunque el paciente siga registrado en el árbol.

### 10.10 cargarDemostracion

Comprueba que no haya registros y agrega cinco pacientes utilizando `registrar`. Se reutiliza ese método para que los datos de demostración respeten las mismas validaciones e inserciones que un registro desde el formulario.

Lanza `IllegalStateException` cuando la sesión no está vacía: no es un DNI mal escrito, sino una operación que no corresponde al estado actual del sistema.

## 11. VentanaTriaje: conectar las acciones con la pantalla

### 11.1 Campos y constructor

La clase extiende `JFrame`, por lo que es una ventana Swing. Tiene un servicio, campos de texto, un combo, modelos de tabla, etiquetas y botones.

Los objetos `DefaultTableModel` conservan las filas que se presentan; los `JTable` las muestran. Son una representación visual de los datos. La fuente de las reglas sigue siendo el servicio y sus estructuras.

El constructor llama a `super(...)` para establecer el título a través del constructor de `JFrame`. Define tamaños, ubicación y distribución; después conecta eventos y ejecuta `actualizar(null)` para mostrar el estado vacío inicial.

`DO_NOTHING_ON_CLOSE` evita cerrar automáticamente antes de consultar la confirmación. Un `WindowAdapter` anónimo sobrescribe `windowClosing`: si no hay registros, cierra; si hay datos, pregunta y solo llama a `dispose()` cuando el usuario acepta. El programa no los guarda en una base de datos.

### 11.2 Métodos de construcción visual

| Método | Parámetros y retorno | Por qué se implementó |
| --- | --- | --- |
| `crearCabecera()` | Sin parámetros; devuelve `JPanel`. | Agrupar título, explicación del orden y resumen de cantidades. |
| `crearFormulario()` | Sin parámetros; devuelve `JPanel`. | Construir entradas, etiquetas y botones de registro/limpieza sin sobrecargar el constructor. |
| `crearAreaPacientes()` | Sin parámetros; devuelve `JPanel`. | Reunir contadores por nivel, siguiente paciente, pestañas y acciones. |
| `crearModelo()` | Sin parámetros; devuelve `DefaultTableModel`. | Crear las mismas columnas para las tres tablas y prohibir edición directa. |
| `crearTabla(modelo)` | Recibe `DefaultTableModel`; devuelve `JScrollPane`. | Configurar una tabla para ese modelo y añadir desplazamiento. |

Los paneles usan gestores de distribución en lugar de ubicar manualmente cada componente con coordenadas fijas:

| Clase visual | Papel concreto |
| --- | --- |
| `BorderLayout` | Divide en norte, sur, centro, este y oeste; se usa para las áreas principales. |
| `GridBagLayout` | Coloca etiquetas y entradas en una cuadrícula flexible en el formulario. |
| `GridBagConstraints` | Indica fila, columna, relleno y márgenes de un componente en esa cuadrícula. |
| `GridLayout` | Distribuye celdas uniformes, por ejemplo cinco contadores en una fila. |
| `FlowLayout` | Coloca botones consecutivamente dentro de una fila. |
| `Insets` | Define separaciones alrededor de un componente. |
| `Dimension`, `Color`, `Font` | Configuran tamaños, colores y tipografía. |
| `JTabbedPane` | Separa espera, historial y registrados por DNI en pestañas. |
| `JScrollPane` | Permite desplazarse cuando las filas exceden el espacio visible. |

En el formulario hay un arreglo de etiquetas y otro de componentes. Un `for` los relaciona por índice. Para cada entrada coloca su etiqueta en la fila `i * 2` y el campo en la siguiente. Evita repetir cinco bloques casi iguales.

`crearModelo()` devuelve una subclase anónima de `DefaultTableModel`. Sobrescribe `isCellEditable(int fila, int columna)` para devolver siempre `false`. Editar visualmente la prioridad o el DNI sin actualizar cola y árbol rompería su coherencia, por lo que estas tablas son de consulta.

No se activa ordenación automática por columnas. El orden de la cola debe representar la atención y el del historial, la pila. La tercera tabla ya recibe el orden por DNI desde InOrden.

### 11.3 Eventos: cuándo se ejecuta cada método

```java
atender.addActionListener(e -> atender());
```

Esta línea registra una acción para cuando se pulse el botón. No atiende a un paciente inmediatamente al construir la ventana. `e` representa el evento; como aquí no se necesitan sus detalles, la acción solo llama a `atender()`.

La lambda es una forma breve de aportar el comportamiento de un manejador. El mismo patrón conecta registrar, limpiar, buscar y deshacer. El botón de demostración tiene un bloque de varias instrucciones: carga los datos, actualiza y captura el posible error de sesión no vacía.

### 11.4 registrar de la vista frente a registrar del servicio

Son métodos distintos en clases distintas:

- `VentanaTriaje.registrar()` no recibe parámetros: lee los campos visibles.
- `ServicioTriaje.registrar(...)` recibe los datos: valida y organiza el registro.

El método de la vista convierte el texto de edad con `Integer.parseInt(edad.getText().trim())`. Después obtiene la prioridad del combo, llama al servicio, limpia el formulario y muestra el turno asignado.

El cast `(Prioridad)` indica que el objeto seleccionado se utilizará como una prioridad. Los valores cargados en el combo proceden del enum.

`NumberFormatException` se captura antes que `IllegalArgumentException` porque es una subclase suya. Si se capturara primero la excepción más general, el caso específico quedaría cubierto por ella. Se muestran mensajes mediante `LE.mostrarError`.

### 11.5 Métodos de las demás acciones

| Método | Qué hace paso a paso | Motivo |
| --- | --- | --- |
| `limpiar()` | Vacía los textos, selecciona nivel 3 y devuelve el foco al DNI. | Preparar el siguiente registro sin borrar pacientes. |
| `atender()` | Llama al servicio; si recibe `null`, avisa; si recibe paciente, actualiza la pantalla. | Convertir un clic en una atención y explicar el resultado al usuario. |
| `deshacer()` | Comprueba que exista historial, pide confirmación, llama al servicio y actualiza. | Permitir revertir la última atención con una decisión explícita del usuario. |
| `buscar()` | Pide DNI con LE; si se cancela, termina; busca, consulta estado y muestra el resultado. | Dar acceso a la búsqueda sin mezclar el algoritmo del árbol con los diálogos. |
| `actualizar(String mensaje)` | Reconstruye las tres tablas, cantidades, contadores, siguiente paciente y botones; cambia el texto de estado si se recibió mensaje. | Mantener coherente toda la pantalla después de modificar datos. |
| `llenar(DefaultTableModel modelo, Paciente[] pacientes)` | Borra filas visuales y agrega una fila por paciente. | Reutilizar el mismo código para los tres órdenes de presentación. |

`return;` en una acción `void` significa «terminar ahora». No devuelve un paciente ni un mensaje. Es útil para cancelar o evitar continuar cuando no hay nadie que atender.

En `buscar`, el programa concatena el paciente con texto. Java utiliza su `toString()` para producir el resumen. La expresión `servicio.estaEnEspera(paciente) ? "En espera" : "Atendido"` decide el texto del estado.

`llenar` usa `modelo.setRowCount(0)`. Esto elimina filas de la tabla, no nodos de las estructuras. Luego `addRow(new Object[]{...})` incorpora campos de distintos tipos en una fila; por ejemplo, número de turno, texto de DNI y prioridad.

`actualizar(null)` refresca los datos sin reemplazar el mensaje inferior. `null` aquí indica ausencia de un mensaje nuevo. La actualización habilita atender solo si hay siguiente paciente; deshacer, si hay historial; demostración, si no hay registros.

## 12. LE: qué se usa y qué se conserva como utilidad

`LE` pertenece a `triaje.biblioteca`. Se adaptó a partir del documento proporcionado, manteniendo la atribución al autor original. El archivo `referencias/LE_original.doc` conserva el original; no es el que se compila para ejecutar el programa.

El constructor `private LE()` impide crear objetos desde fuera. Sus métodos son estáticos: se invocan como `LE.mostrarError(...)`, sin `new LE()`. No necesitan guardar datos propios de cada instancia.

| Método | Retorno y comportamiento | Motivo |
| --- | --- | --- |
| `leerString(mensaje)` | Texto ingresado o `null` si se cancela. | Pedir una entrada mediante `JOptionPane`; se utiliza para buscar DNI. |
| `leerObligatorio(mensaje)` | Texto sin espacios externos; si se cancela, lanza `CancellationException`. | Compartir el tratamiento de cancelación entre lecturas de tipos primitivos. |
| `leerChar(mensaje)` | Un `char` cuando el texto tiene longitud uno. | Evitar acceder a una posición inexistente y pedir de nuevo una entrada de longitud inválida. |
| `leerInt(mensaje)` | Un `int`; reintenta ante formato incorrecto. | Centralizar la lectura validada de enteros. |
| `leerLong(mensaje)` | Un `long`; reintenta ante formato incorrecto. | Permitir enteros de mayor rango. |
| `leerDouble(mensaje)` | Un `double` finito. | Leer decimales y rechazar infinito o NaN. |
| `leerFloat(mensaje)` | Un `float` finito. | La misma finalidad para el tipo `float`. |
| `mostrarAdvertencia(mensaje)` | `void`; diálogo de advertencia. | Avisar, por ejemplo, que no se encontró un DNI. |
| `mostrarError(mensaje)` | `void`; diálogo de error. | Explicar validaciones fallidas. |
| `mostrarInformacion(mensaje)` | `void`; diálogo informativo. | Conservar la utilidad general; no implica que exista el antiguo botón de temas. |
| `mostrarPregunta(mensaje)` | `void`; diálogo con icono de pregunta. | Mostrar un mensaje con ese estilo. No devuelve una respuesta sí/no. |
| `mostrarPreguntaOpcion2(mensaje)` | Código `int` de respuesta. | Pedir sí/no; se utiliza al deshacer o cerrar. |
| `mostrarPreguntaOpcion3(mensaje)` | Código `int` de respuesta. | Ofrecer sí/no/cancelar en usos de la biblioteca que lo necesiten. |
| `mostrarResultado(mensaje)` | `void`; diálogo de resultado. | Mostrar la ficha del paciente buscado. |

Las lecturas numéricas contienen `while (true)`. El ciclo se repite hasta un `return` válido o hasta que una excepción como cancelación sale del método. Un bucle de reintentos evita añadir una nueva llamada recursiva por cada error del usuario.

Aunque el nombre `leerObligatorio` sugiere una entrada requerida, ese ayudante solo comprueba cancelación y aplica `trim()`. El rechazo del texto vacío ocurre después, al convertirlo a número o verificar la longitud en `leerChar`.

No todos los métodos de LE son llamados por esta aplicación. La edad del formulario se convierte directamente en la vista; no se pide mediante `LE.leerInt`. Se conservan las demás operaciones como parte de la biblioteca.

## 13. Main: cómo empieza la ejecución

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        // Configuración del estilo y creación de la ventana.
        new VentanaTriaje().setVisible(true);
    });
}
```

Este es un fragmento simplificado del arranque. La versión real intenta configurar primero el estilo visual del sistema.

1. Java entra en `main` al ejecutar `triaje.Main`.
2. `SwingUtilities.invokeLater` programa la creación de la interfaz en el hilo de eventos de Swing.
3. `UIManager.setLookAndFeel(...)` intenta aplicar la apariencia del sistema.
4. Si esa configuración falla con las excepciones previstas, se registra un mensaje con `Logger` y se sigue usando el estilo disponible.
5. Se construye `VentanaTriaje` y se hace visible.

Se implementa así porque los componentes Swing deben manejarse desde su hilo de eventos. `main` es `static` para que el arranque no necesite crear un objeto `Main`. El constructor privado evita instancias innecesarias de esta clase de inicio.

`String[] args` permite recibir argumentos de línea de comandos, aunque este proyecto no los usa. `Main.class.getName()` obtiene el nombre de la clase para el registro de mensajes. El `|` dentro de `catch (A | B ex)` agrupa tipos de excepción; no es el operador `||` de una condición booleana.

## 14. Seguir una operación completa

### 14.1 Registrar a Ana

| Paso | Clase responsable | Resultado |
| --- | --- | --- |
| 1. Pulsar Registrar | `VentanaTriaje` | Lee DNI, nombre, edad, motivo y prioridad. |
| 2. Convertir edad | `VentanaTriaje` | Obtiene un entero o muestra error de formato. |
| 3. Solicitar registro | `ServicioTriaje` | Asigna el próximo turno. |
| 4. Construir y validar | `Paciente` | Obtiene un objeto válido o lanza excepción. |
| 5. Comprobar DNI | `ArbolBinario`, llamado por el servicio | Determina si ya existe. |
| 6. Insertar | Árbol y cola | El árbol la ubica por DNI; la cola por prioridad y turno. |
| 7. Devolver paciente | `ServicioTriaje` | La vista conoce el turno y nombre registrados. |
| 8. Refrescar | `VentanaTriaje` | Actualiza tablas, contadores, siguiente y botones. |

### 14.2 Atender y deshacer con los cinco datos de demostración

| Momento | Cola: próximo primero | Pila: tope primero | Total en ABB |
| --- | --- | --- | --- |
| Después de cargar | Luis, José, Marta, Ana, Rosa | Vacía | 5 |
| Atender una vez | José, Marta, Ana, Rosa | Luis | 5 |
| Atender otra vez | Marta, Ana, Rosa | José, Luis | 5 |
| Deshacer una vez | José, Marta, Ana, Rosa | Luis | 5 |

El árbol conserva los cinco porque todos siguen registrados. Buscar a Luis después de estas acciones devuelve el paciente y la vista informa «Atendido». Buscar a José informa «En espera».

### 14.3 Dónde se decide cada cosa

| Decisión | Lugar |
| --- | --- |
| Si un DNI tiene formato válido | Constructor de `Paciente` y `ServicioTriaje.buscar`. |
| Si ya existe ese DNI | `ServicioTriaje.registrar`, consultando el árbol. |
| Quién va primero por prioridad | `Paciente.compareTo`, usado por `ColaPrioridad.enqueue`. |
| A qué rama del árbol ir | Comparación de claves dentro de `ArbolBinario`. |
| Si mostrar «En espera» | `ServicioTriaje.estaEnEspera`, consultado por la vista. |
| Cómo se ve el resultado | `VentanaTriaje` y `LE`. |

## 15. Palabras reservadas que aparecen en el código

Una palabra reservada forma parte del lenguaje y no puede usarse libremente como nombre de variable o clase. La tabla incluye las que aparecen en los archivos Java revisados, incluidos tipos primitivos de LE y la sintaxis de las pruebas.

| Palabra | Explicación sencilla | Ejemplo del proyecto y motivo |
| --- | --- | --- |
| `package` | Declara el grupo al que pertenece una clase. | `package triaje.modelo;` organiza clases por responsabilidad. |
| `import` | Permite usar nombres de tipos de otros paquetes sin escribir siempre su nombre completo. | `import triaje.biblioteca.LE;`. No copia su código. |
| `public` | Hace accesible una declaración desde otras clases, según el contexto. | `public Paciente buscar(...)` permite llamar al servicio desde la vista. |
| `private` | Restringe el acceso al interior de la clase que declara el miembro. | `private Nodo<T> frente;` evita que la vista cambie enlaces. |
| `class` | Declara una clase. También participa en literales de clase como `Main.class`. | `public final class Paciente` define el tipo; `Main.class` representa su objeto de clase. |
| `interface` | Declara un contrato de operaciones. | `interface Cola<T>` describe qué ofrece una cola. |
| `enum` | Declara constantes de un tipo enumerado. | `enum Prioridad` limita los niveles válidos. |
| `extends` | Indica herencia o una restricción de tipo genérico. | `extends JFrame`, `Cola extends Iterable` y `T extends Comparable<T>` tienen contextos distintos. |
| `implements` | Declara que una clase cumple una interfaz. | `Paciente implements Comparable<Paciente>`. |
| `final` | En una variable impide reasignarla; en una clase impide heredar de ella. | `final int turno`, `final class Pila`. No significa que todo objeto referenciado sea inmutable. |
| `static` | Hace que un miembro pertenezca a la clase, no a una instancia particular. | `LE.leerString(...)` y `Main.main(...)`. |
| `void` | Indica que un método no devuelve un valor. | `push(T dato)` modifica la pila; no devuelve un objeto. |
| `new` | Crea una instancia o un arreglo. | `new Paciente(...)`, `new int[5]`. |
| `this` | Se refiere al objeto actual. | `this.dni = dni` distingue campo y parámetro. |
| `super` | Accede a la parte heredada; en el constructor llama al constructor de la superclase. | `super("Sistema de triaje...")` inicializa `JFrame`. |
| `return` | Termina un método y, si corresponde, entrega un valor. | `return dato`, `return null`, `return;`. |
| `if` | Ejecuta un bloque si se cumple una condición. | `if (actual == null)` detecta el sitio de inserción. |
| `else` | Ejecuta la alternativa cuando el `if` no se cumple. | Elegir rama derecha o tratar una clave duplicada. |
| `while` | Repite mientras una condición sea verdadera. | Avanzar por nodos o volver a pedir un número. |
| `for` | Expresa un recorrido o repetición. | `for (int i = 0; ...)` y `for (Paciente p : espera)`. |
| `try` | Delimita instrucciones cuyos errores se quieren tratar. | Convertir el texto de edad a entero. |
| `catch` | Captura un tipo de excepción producido dentro del `try`. | Mostrar un mensaje por `NumberFormatException`. |
| `throw` | Lanza una excepción concreta. | Rechazar un DNI duplicado con `throw new IllegalArgumentException(...)`. |
| `int` | Tipo primitivo entero de 32 bits. | Turno, edad, contadores y niveles. |
| `long` | Tipo primitivo entero de 64 bits. | `serialVersionUID` y `leerLong`. |
| `boolean` | Tipo primitivo con valores verdadero o falso. | Resultado de `isEmpty` y `estaEnEspera`. |
| `char` | Unidad de texto UTF-16 de 16 bits. | Retorno de `leerChar`. Algunos símbolos Unicode necesitan dos unidades `char`. |
| `double` | Número decimal binario de 64 bits. | `leerDouble` y propiedades numéricas de distribución visual. |
| `float` | Número decimal binario de 32 bits. | `leerFloat` y tamaños de fuente como `26f`. |

`abstract` no está escrito en estas declaraciones de la interfaz, aunque sus métodos sin cuerpo tienen carácter abstracto. `protected`, `switch`, `break` y `throws` no forman parte de la lógica escrita en esta versión. No hay que afirmar que todo término de Java se utilizó en el proyecto.

### 15.1 Final aplicado a una referencia

```java
private final Pila<Paciente> historial = new Pila<>();
```

Se puede ejecutar `historial.push(paciente)` porque cambia el contenido de la pila. No se puede reasignar el campo con `historial = new Pila<>()` después de inicializarlo. El mismo principio explica por qué se puede modificar `posicion[0]` en un arreglo declarado `final`.

### 15.2 Ausencia de public no significa private

`Nodo` y `NodoArbol` no declaran `public` ni `private` en su clase de nivel superior: tienen acceso de paquete. Las clases del paquete `triaje.estructuras` pueden utilizarlas. Esta elección mantiene los detalles de enlaces fuera de la interfaz pública del sistema.

## 16. Elementos importantes que NO son palabras reservadas

| Elemento | Qué es | Uso concreto |
| --- | --- | --- |
| `null` | Literal que representa ausencia de una referencia. | Árbol vacío, fin de lista, búsqueda sin resultado o cancelación. No equivale a cero ni a cadena vacía. |
| `true`, `false` | Literales booleanos. | Resultados de condiciones y métodos de consulta. |
| `String` | Clase para texto. | DNI, nombre, motivo y mensajes. |
| `Integer`, `Long`, `Double`, `Float` | Clases relacionadas con tipos primitivos. | Conversión de texto, comparación y verificación de valores finitos. |
| `T` | Nombre elegido para un parámetro de tipo. | Hace genéricos los nodos, cola, pila y árbol. Podría tener otro nombre. |
| `Paciente`, `frente`, `actual`, `dato`, `raiz` | Identificadores elegidos por quien programa. | Nombran clases, campos y variables. No son instrucciones especiales. |
| `main`, `getDni`, `compareTo`, `toString` | Nombres de métodos. | Algunos tienen un papel convencional o contractual; no son palabras reservadas. |
| `@Override` | Anotación. | Pide al compilador comprobar que el método sobrescribe o implementa otro declarado por un supertipo. |
| `@SuppressWarnings("serial")` | Anotación. | Suprime advertencias de serialización; no guarda pacientes en disco. |
| `serialVersionUID` | Campo convencional de serialización. | Aparece porque Swing tiene tipos serializables. No implementa persistencia en esta aplicación. |
| `Iterable<T>` | Interfaz de Java. | Permite el uso de `for-each`. |
| `Iterator<T>` | Interfaz para un objeto de recorrido. | Define `hasNext()` y `next()`. |
| `Comparable<T>` | Interfaz de comparación. | Define `compareTo`, utilizado por la cola. |
| `Function<T, String>` | Interfaz funcional de transformación. | Recibe paciente y entrega DNI con `apply`. |
| `Consumer<T>` | Interfaz funcional de acción. | Recibe un dato y lo procesa con `accept`, sin retorno. |
| `Runnable` | Interfaz funcional de una acción sin parámetros ni retorno. | Se usa en las pruebas para representar acciones que deberían lanzar un error. |
| `Objects.requireNonNull` | Método de utilidad. | Devuelve el mismo objeto si existe; lanza excepción si es nulo. |
| `IllegalArgumentException` | Clase de excepción. | Dato o argumento inválido. |
| `IllegalStateException` | Clase de excepción. | Operación incompatible con el estado actual, como cargar demo con registros. |
| `CancellationException` | Clase de excepción. | Comunica cancelación en lectores que deben devolver un primitivo. |
| `NoSuchElementException` | Clase de excepción. | Informa que se llamó a `next` sin otro elemento. |

### 16.1 Símbolos y expresiones que debes poder leer

| Símbolo o forma | Significado con un ejemplo |
| --- | --- |
| `=` | Asignación: `frente = nuevo` cambia una referencia. |
| `==`, `!=` | Igualdad/desigualdad de primitivos o identidad de referencias. Para comprobar ausencia se usa `actual == null`. |
| `.equals(...)` | Método de igualdad de contenido según el tipo. Con `String`, compara texto. |
| `<`, `>`, `<=`, `>=` | Comparaciones; permiten interpretar el signo de `compareTo`. |
| `&&` | Y lógico con cortocircuito: si la primera condición es falsa, no evalúa la segunda. |
| `\|\|` | O lógico con cortocircuito: si la primera condición es verdadera, no evalúa la segunda. |
| `!` | Negación: `!isEmpty()` significa «no está vacía». |
| `condicion ? a : b` | Operador ternario: produce `a` si se cumple, de lo contrario `b`. |
| `++`, `--` | Incrementar o disminuir uno. En forma posterior, primero se usa el valor anterior y después se actualiza. |
| `+` | Suma numérica o concatenación cuando interviene texto. |
| `[]` | Declaración o acceso a un arreglo: `Paciente[]`, `cantidades[0]`. |
| `<>` | Sintaxis de genéricos; el diamante vacío en `new Pila<>()` permite inferir el tipo. |
| `->` | Lambda: comportamiento que se pasa como argumento, por ejemplo `e -> atender()`. |
| `::` | Referencia a método: `Paciente::getDni` equivale aquí a extraer el DNI del paciente recibido. |
| `.` | Acceso a miembro: `tope.valor`, `paciente.getDni()`. |
| `:` en `for` | Separa la variable y el origen del recorrido: `for (Paciente p : espera)`. |
| `(Prioridad)` | Conversión explícita de tipo o cast. |
| `\n` | Escape de salto de línea dentro de un literal de texto. |
| `1L`, `26f` | Literales con sufijo que indica `long` o `float`. |
| `;` | Termina una instrucción; en el `for` tradicional separa sus tres partes. |
| `{ ... }` | Agrupa instrucciones o el cuerpo de una clase/método; también inicializa arreglos en ciertos contextos. |

Ejemplo de ternario del árbol:

```java
actual = comparacion < 0 ? actual.izquierdo : actual.derecho;
```

Equivale a este fragmento explicativo:

```java
if (comparacion < 0) {
    actual = actual.izquierdo;
} else {
    actual = actual.derecho;
}
```

En las pruebas, `servicio.buscar(dni) == paciente` comprueba que se devuelve exactamente la misma instancia. En cambio, `dni.equals(otroDni)` compara los caracteres de dos textos. Usar `==` para comparar el contenido de dos `String` puede producir resultados incorrectos.

La expresión de prueba `Class<? extends RuntimeException>` acepta un objeto de clase correspondiente a `RuntimeException` o a una subclase. Aquí `?` es un comodín genérico, no parte del operador ternario. `tipo.isInstance(ex)` comprueba si la excepción recibida pertenece a ese tipo.

## 17. Pruebas: por qué se creó cada grupo

`PruebasTriaje` se ejecuta sin JUnit ni descargas. Tiene un contador estático de verificaciones y un método `main` que llama a los grupos de pruebas.

| Método | Qué comprueba | Motivo |
| --- | --- | --- |
| `comprobar(boolean condicion, String mensaje)` | Incrementa el contador y lanza `AssertionError` si la condición es falsa. | Detener la prueba en un resultado incorrecto con un mensaje útil. |
| `esperarError(tipo, accion)` | Ejecuta un `Runnable` y comprueba que lance la excepción prevista. | Verificar que entradas inválidas se rechacen, no solo probar casos exitosos. |
| `probarEstructurasVacias()` | Extracción y consulta sin elementos, reutilización e iteradores agotados. | Evitar errores al iniciar o vaciar el sistema. |
| `probarPrioridadesYDeshacer()` | Prioridades, FIFO, nuevas llegadas y deshacer repetido. | Comprobar que mover pacientes conserva las reglas de atención. |
| `probarValidaciones()` | Formatos, límites, duplicados y contadores tras errores. | Verificar que un dato rechazado no se registre parcialmente por un error normal de validación. |
| `probarBusquedaYCopias()` | Identidad del paciente buscado, copia de arreglos y conteo por nivel. | Asegurar consultas correctas y aislamiento de las estructuras. |
| `probarTodosLosNiveles()` | Orden completo del nivel 1 al 5. | Cubrir todos los valores del enum. |
| `probarArbolBinario()` | Vacío, raíz, ambas ramas, claves ausentes, duplicados, InOrden e inserción ordenada. | Verificar la estructura independientemente de Swing. |
| `probarIndiceDePacientes()` | Orden por DNI y continuidad de búsqueda al atender/deshacer. | Verificar la integración entre árbol, cola y pila. |

`ArrayList` y `Arrays.asList` aparecen en las pruebas para recoger y comparar secuencias esperadas. No reemplazan la implementación propia de los nodos del proyecto.

`AssertionError` es un tipo de `Error`, no una `RuntimeException`. Se lanza explícitamente desde la prueba. No se utiliza la palabra reservada `assert`, por lo que no hace falta habilitar `-ea`.

En NetBeans se puede ejecutar el destino `test` de `build.xml`. Las comprobaciones abarcan las operaciones conservadas y su integración. Eso verifica la lógica automatizada; no significa que cada diálogo o detalle visual haya sido probado automáticamente.

## 18. Eficiencia y límites que conviene explicar correctamente

Sea `n` la cantidad en espera, `r` el total registrado y `h` la altura del ABB. Como el DNI tiene longitud fija, su comparación se considera de costo constante para este análisis.

| Operación | Costo temporal | Explicación |
| --- | --- | --- |
| Insertar en cola | O(n) en el peor caso | Puede recorrer la lista hasta la posición correcta. |
| Extraer de cola | O(1) | Cambia el frente y el contador. |
| `push` y `pop` | O(1) | Modifican el tope sin recorrer. |
| `peek`, `size`, `isEmpty` | O(1) | Consultan una referencia o contador. |
| Insertar/buscar en ABB | O(h) | Recorre un camino desde la raíz. |
| Registrar en el servicio | O(h + n) | Comprueba/inserta en árbol y ordena en la cola. |
| Deshacer en el servicio | O(n) | Retira de pila en O(1), pero reinserta en cola. |
| `estaEnEspera` | O(n) | Busca secuencialmente por turno en la cola. |
| Buscar y mostrar estado | O(h + n) en el peor caso | La búsqueda usa árbol, pero el estado se consulta en la cola. |
| El recorrido completo InOrden | O(r) | Visita todos los nodos. |
| Refrescar las tablas | O(r) | Reconstruye las filas a partir de los datos actuales. |

Si el ABB queda equilibrado, su altura crece como O(log r). Si los DNI llegan ordenados, puede degenerar en una cadena y tener altura O(r). Este código no implementa AVL ni otras rotaciones, por lo que no garantiza búsqueda logarítmica en todos los casos.

La recursión de inserción e InOrden utiliza O(h) de pila de llamadas. Un árbol extremadamente profundo puede agotar esa pila. La búsqueda usa un `while` y no añade una llamada recursiva por nivel.

La memoria de estructuras crece como O(r). Aunque cada paciente aparece en varias referencias, sus datos no se clonan por cada referencia. Los arreglos y las tablas requieren además espacio proporcional al número de registros.

Atender dentro del servicio es O(1), pero pulsar el botón también refresca la pantalla. No debe presentarse la acción completa con refresco como si todo su trabajo fuera constante.

## 19. Preguntas frecuentes para defender el diseño

**¿Por qué no usar el árbol para decidir a quién atender?**

Este árbol está ordenado por DNI. Su mínimo no identifica la mayor prioridad. La cola está ordenada por prioridad y turno, que son los criterios de atención.

**¿Por qué el árbol no elimina a un paciente atendido?**

Porque el usuario debe poder buscarlo después y el sistema debe seguir rechazando el mismo DNI durante la sesión. Atender cambia su ubicación entre cola e historial, no su existencia como registrado.

**¿Por qué no modificar el paciente al deshacer?**

La intención es devolver el mismo registro, con su turno y prioridad originales. Crear un registro nuevo alteraría su posición y podría duplicar su identidad.

**¿Por qué `pop` y `dequeue` guardan un dato antes de mover el enlace?**

Necesitan devolver el elemento que sale. Si primero avanzaran el tope o frente, dejarían de referirse al nodo que se debe extraer. Guardar `T dato` conserva su valor para retornarlo.

**¿Por qué se devuelve null cuando no hay resultado?**

El contrato elegido permite representar ausencia sin fabricar un paciente vacío. El llamador debe comprobarlo antes de usar getters. No se utiliza `null` como dato almacenado en las estructuras.

**¿Por qué algunos métodos devuelven void y otros Paciente, T, boolean o int?**

El tipo depende de lo que necesita el llamador. Insertar modifica una estructura y puede ser `void`; extraer debe entregar el dato; comprobar vacío responde sí/no; contar responde con un entero. El retorno no se elige por el nombre del método, sino por su responsabilidad.

**¿Por qué la interfaz no conecta nodos directamente?**

Para que un cambio de diseño visual no obligue a reescribir algoritmos, y para que los algoritmos puedan comprobarse sin ventanas. También evita que una acción visual altere enlaces saltándose las reglas del servicio.

**¿Por qué se llama a actualizar después de cada operación?**

Las estructuras no actualizan automáticamente las filas de Swing en este diseño. El método convierte el estado actual del servicio en lo que ve el usuario.

**¿Por qué los métodos públicos del árbol llaman a otros privados?**

El usuario de la clase debería indicar «insertar este dato» o «recorrer en orden», sin gestionar la raíz. Los privados reciben el nodo actual necesario para resolver recursivamente cada subárbol.

**¿Por qué la pila no tiene una interfaz TADPila separada?**

La pila se implementó como una clase genérica con sus operaciones. La interfaz explícita de TAD del proyecto es `Cola<T>`. Una pila puede entenderse como un TAD por sus operaciones y comportamiento sin que exista obligatoriamente un archivo de interfaz adicional.

**¿Por qué se conserva solo InOrden como recorrido?**

Porque produce el listado ordenado por DNI que utiliza la pantalla. Los otros recorridos y las métricas del árbol se retiraron al limitar la clase a las operaciones que usa la aplicación.

**¿Es exactamente el código de la PPT?**

Se adapta su estructura de nodo y el recorrido InOrden. El proyecto encapsula los nodos, usa acciones `Consumer` para procesar visitas y agrega la ordenación de ABB por DNI. La inserción y búsqueda ordenadas son una ampliación, anunciada como siguiente tema en la PPT.

## 20. Ruta de estudio y explicación breve

Para leer el código sin perderse, sigue este orden: `Prioridad`, `Paciente`, `Nodo`, `Cola`, `ColaPrioridad`, `Pila`, `NodoArbol`, `ArbolBinario`, `ServicioTriaje`, `LE`, `VentanaTriaje`, `Main` y finalmente `PruebasTriaje`.

Para explicar cualquier método, usa estas cinco preguntas:

1. ¿Qué necesidad concreta resuelve?
2. ¿Qué recibe y por qué necesita esos datos?
3. ¿Qué condición especial comprueba, por ejemplo estructura vacía o dato inválido?
4. ¿Qué referencias, contadores o valores cambia?
5. ¿Qué devuelve y quién utiliza ese resultado?

Ejemplo aplicado a `deshacerUltimaAtencion`: «Resuelve devolver el último atendido a espera. No recibe parámetros porque la pila identifica esa atención. Si el historial está vacío devuelve null. En otro caso retira al paciente de la pila, lo reinserta en la cola conservando prioridad y turno, y lo devuelve para que la vista muestre el resultado. El árbol sigue guardando su referencia».

Una presentación general del proyecto puede comenzar así:

> El sistema separa datos, estructuras, reglas e interfaz. Paciente guarda los datos y define cómo comparar prioridad y turno. La cola decide quién será atendido; la pila permite deshacer la última atención; el árbol permite buscar por DNI y listar los registros en orden. ServicioTriaje coordina estas operaciones y VentanaTriaje las ofrece mediante botones y tablas. Las pruebas comprueban que los movimientos conserven las reglas.

## 21. Alcance de esta documentación

Se revisaron las doce unidades de código de `src/triaje`, la clase `test/triaje/PruebasTriaje.java`, `README.md` y la configuración de compilación del proyecto. Las referencias a la PPT corresponden a `S13_Sesion25AED_Arboles_Generales_y_Binarios (1).pptx`, leída al incorporar el árbol. Los conceptos conservados se relacionan con las láminas 14–15, 20 y 30.

Esta guía documenta el comportamiento actual. No incorpora base de datos, guardado al cerrar, edición de prioridades, eliminación de pacientes, balanceo de árboles ni botones para visualizar todos los recorridos. Esas funciones requerirían decisiones e implementación adicionales.
