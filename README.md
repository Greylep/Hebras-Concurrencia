GUÍA MAESTRA: HILOS, CONCURRENCIA Y SINCRONIZACIÓN (JAVA)
Esta guía condensa la lógica de abordaje, la teoría fundamental y los patrones de arquitectura necesarios para resolver cualquier problema de concurrencia en Java, basada en el análisis de proyectos reales (Fibonacci, MergeSort, Productores/Consumidores, Gestión de Recursos).

1. LA LÓGICA DE ABORDAJE (Mentalidad de Desarrollador)
Antes de escribir una sola línea de código, debes responder a estas tres preguntas en orden. Este es el "algoritmo mental" para estructurar tu solución.

Paso 1: Identificar el Recurso Compartido (El Monitor)
Pregunta: ¿Qué datos o recursos van a ser tocados por varios hilos a la vez?

Ejemplo: Una variable de temperatura, una lista de números, un array de pistas de prueba, una cola de usuarios en un ascensor.

Acción: Esto se convertirá en tu clase Monitor (Objeto Compartido). Aquí es donde vivirán las variables private y los métodos synchronized.

Paso 2: Identificar a los Actores (Los Hilos)
Pregunta: ¿Quiénes realizan el trabajo y qué rol tienen?

Roles:

Trabajador Independiente: Calcula algo y termina (ej. Fibonacci, MergeSort).

Productor: Genera datos (ej. Sensor).

Consumidor: Procesa datos (ej. Controlador).

Solicitante: Pide acceso a un recurso y espera (ej. Vehículo, Usuario de Ascensor).

Acción: Estas serán tus clases que extienden de Thread (o implementan Runnable).

Paso 3: Definir la Estrategia de Coordinación
Pregunta: ¿Cómo deben esperar los hilos?

Opción A (Agregación): ¿El hilo padre necesita el resultado de los hijos para continuar? -> Usa join().

Opción B (Coordinación de Estado): ¿Un hilo debe esperar a que el recurso cambie de estado (ej. de vacío a lleno)? -> Usa wait() / notifyAll() dentro del Monitor.

2. EL KIT DE HERRAMIENTAS (Teoría Aplicada)
A. Creación de Hilos
Existen dos formas principales. Elige según la necesidad:

extends Thread: La más común en los ejemplos vistos.

Ventaja: Sintaxis directa (this.start()).

Desventaja: No puedes heredar de otra clase.

Uso: public class MiHilo extends Thread { ... }

implements Runnable:

Ventaja: Permite heredar de otra clase (ej. extends Avion implements Runnable).

Uso: Thread t = new Thread(new MiRunnable()); t.start();

B. Ciclo de Vida Crítico
start(): ¡OBLIGATORIO! Crea el nuevo contexto de ejecución (el nuevo hilo) y llama internamente a run().

run(): Contiene el código que ejecuta el hilo. NUNCA lo llames directamente si quieres concurrencia (si lo haces, se ejecuta secuencialmente en el main).

C. Sincronización (El Monitor)
synchronized: La llave maestra. Garantiza Exclusión Mutua. Solo un hilo puede estar dentro de un método (o bloque) sincronizado de un objeto a la vez.

Regla de Oro: Todo método que lea o escriba variables compartidas (private) debe ser synchronized.

D. Comunicación entre Hilos (Coordinación)
Estos métodos SOLO funcionan dentro de un bloque synchronized.

wait(): "Me duermo y suelto la llave".

El hilo se bloquea.

Libera el monitor (permite que otros entren a métodos sincronizados).

Espera a ser despertado.

notify(): "Despierto a uno". Despierta a un solo hilo aleatorio que esté en wait().

notifyAll(): "Despierto a todos". Despierta a todos los hilos en wait().

Recomendación: Ante la duda, usa notifyAll() para evitar que un hilo se quede dormido para siempre por error (deadlock).

E. Finalización
join(): "Espero a que termines". El hilo que llama a t.join() se bloquea hasta que el hilo t muera. Fundamental para recursividad y para cerrar el main limpiamente.

3. RECETAS DE CÓDIGO (Plantillas Genéricas)
Patrón 1: El Monitor Robusto (Gestión de Recursos)
Úsalo para Productores/Consumidores, Accesos a Pistas, Ascensores, Inventarios.

Java

public class RecursoCompartido {
    // 1. Variables de Estado
    private boolean disponible = false;
    private int cantidad = 0;

    // 2. Método que espera para PRODUCIR/ENTRAR
    public synchronized void poner(int dato) {
        // A. Bucle de Espera (SIEMPRE WHILE, NUNCA IF)
        while (disponible == true) { // Si está lleno, espero
            try {
                wait(); // Suelto el monitor y espero
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // B. Lógica de Negocio
        this.cantidad = dato;
        this.disponible = true; // Cambio estado
        System.out.println("Producido: " + dato);

        // C. Notificación
        notifyAll(); // Despierto a los consumidores
    }

    // 3. Método que espera para CONSUMIR/SALIR
    public synchronized int quitar() {
        // A. Bucle de Espera
        while (disponible == false) { // Si está vacío, espero
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // B. Lógica de Negocio
        int valor = this.cantidad;
        this.disponible = false; // Cambio estado
        System.out.println("Consumido: " + valor);

        // C. Notificación
        notifyAll(); // Despierto a los productores
        return valor;
    }
}
Patrón 2: El Trabajador Recursivo (Divide y Vencerás)
Úsalo para Fibonacci, MergeSort, Búsquedas masivas.

Java

public class TareaRecursiva extends Thread {
    private int dato;
    public int resultado; // Público para que el padre lo lea

    public TareaRecursiva(int dato) { this.dato = dato; }

    @Override
    public void run() {
        // 1. Caso Base
        if (dato <= 1) {
            resultado = dato;
            return;
        }

        // 2. Dividir
        TareaRecursiva hijo1 = new TareaRecursiva(dato - 1);
        TareaRecursiva hijo2 = new TareaRecursiva(dato - 2);

        // 3. Iniciar Hijos (Paralelismo)
        hijo1.start();
        hijo2.start();

        try {
            // 4. Esperar Resultados (Sincronización)
            hijo1.join();
            hijo2.join();

            // 5. Agregar Resultados
            this.resultado = hijo1.resultado + hijo2.resultado;
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
Patrón 3: El Trabajador Cíclico
Úsalo para Sensores, Controladores, Relojes.

Java

public class Trabajador extends Thread {
    private RecursoCompartido monitor;

    public Trabajador(RecursoCompartido monitor) { this.monitor = monitor; }

    @Override
    public void run() {
        try {
            while (true) { // O un for loop finito
                // 1. Interactuar con Monitor (Bloqueante)
                monitor.poner(new Random().nextInt());

                // 2. Simular Tiempo de Trabajo
                Thread.sleep(1000); 
            }
        } catch (InterruptedException e) {
            // Gestión de interrupción
        }
    }
}
4. TUTORIAL PASO A PASO: EJEMPLO "EL PUENTE DE UN SOLO CARRIL"
Imagina que tienes que programar un puente donde solo pueden pasar coches en una dirección a la vez (Norte o Sur).

Paso 1: Crear el Monitor (Puente.java)

Variables: cochesEnPuente (int), direccionActual (String "NORTE"/"SUR").

Método entrarNorte():

synchronized.

while (cochesEnPuente > 0 && direccionActual == "SUR") { wait(); }.

cochesEnPuente++; direccionActual = "NORTE".

Método entrarSur(): (Lógica inversa).

Método salir():

synchronized.

cochesEnPuente--.

if (cochesEnPuente == 0) notifyAll(); (Si el puente se vacía, avisa a todos para que el otro lado pueda intentar entrar).

Paso 2: Crear el Hilo (Coche.java)

Atributos: Puente, direccion.

run():

puente.entrarNorte() (o Sur según toque).

Thread.sleep(500) (Cruzar puente).

puente.salir().

Paso 3: El Main (Simulacion.java)

Instanciar Puente p = new Puente();.

Crear array de Coche. Pasar p a todos.

Bucle for: coches[i].start().

Bucle for: coches[i].join() (para esperar a que acabe la simulación).

5. ERRORES COMUNES (DEBUGGING MENTAL)
El programa se congela (Deadlock):

¿Estás usando notify() en lugar de notifyAll()?

¿Olvidaste poner el notifyAll() al final del método productor o consumidor?

¿Hay alguna excepción dentro del try-catch que se "comió" el notifyAll()? (Usa finally si es necesario).

Datos inconsistentes (Race Condition):

¿Olvidaste la palabra synchronized en el método que modifica la variable?

¿Estás compartiendo una variable static sin sincronizar la clase?

El hilo no hace nada en paralelo:

¿Llamaste a hilo.run() en vez de hilo.start()? (Error clásico).

Excepción IllegalMonitorStateException:

¿Estás llamando a wait() o notify() desde un método que NO es synchronized?

El main termina antes que los hilos:

Te faltó hacer los join() de los hilos al final del main.
