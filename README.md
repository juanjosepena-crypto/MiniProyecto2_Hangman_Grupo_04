# Miniproyecto 2 · Hangman (El ahorcado) — Grupo 04

Aplicación JavaFX (arquitectura MVC) en la que una persona juega contra el computador:
el computador elige una palabra secreta de `palabras.txt` y el jugador gana si la
descubre antes de cometer **6 errores**. El enunciado está en
[`doc/Miniproyecto_2_Hangman.pdf`](doc/Miniproyecto_2_Hangman.pdf).

## Requisitos

- **JDK 17** (probado con Amazon Corretto 17).
- No hace falta instalar Maven: el proyecto trae el *wrapper* (`mvnw` / `mvnw.cmd`),
  que descarga Maven 3.8.5 y JavaFX 17 la primera vez.

## Cómo levantarlo

Desde la raíz del proyecto (donde está `palabras.txt`):

```bash
# macOS / Linux
./mvnw javafx:run

# Windows
mvnw.cmd javafx:run
```

**Desde IntelliJ:** abrir la carpeta como proyecto Maven, abrir la pestaña *Maven* y
ejecutar `Plugins > javafx > javafx:run`. (Si se ejecuta `Main` directamente, verificar
que el *working directory* sea la raíz del proyecto para que encuentre `palabras.txt`.)

> `palabras.txt` y `historial.txt` se leen/escriben en el **directorio de trabajo**
> (la raíz del proyecto). `historial.txt` se crea solo al terminar la primera partida.

## Cómo se juega

1. Escribir el nombre del jugador (no vacío y sin comas) y pulsar **Nueva partida**.
   Se lee `palabras.txt`, se elige una palabra al azar y aparece una casilla vacía
   por letra y *Intentos restantes: 6 de 6*.
2. **Teclear letras directamente** (sin escribirlas en un campo ni confirmar):
   - Letra que está en la palabra → se revelan todas sus posiciones
     (*«La letra A aparece 3 veces.»*).
   - Letra nueva que no está → se descuenta un intento.
   - Letra ya probada o dato inválido (número, símbolo, tilde, espacio…) → se informa
     y **no** se descuentan intentos.
3. Al completar la palabra se muestra **Victoria**; al sexto error, **Derrota**. En
   ambos casos se revela la palabra, se agrega una línea a `historial.txt` y se dejan
   de procesar teclas hasta pulsar otra vez **Nueva partida**.
4. **Ver historial** muestra en una tabla las partidas guardadas (o *«No hay partidas
   guardadas.»* si el archivo aún no existe).

Letras válidas: `a`–`z` y `ñ` (mayúsculas se aceptan y se tratan como minúsculas).

## Archivos de texto

| Archivo | Formato | Cuándo se usa |
|---|---|---|
| `palabras.txt` | Una palabra por línea, minúsculas, sin tildes | Se lee **al iniciar cada partida**. Si falta, no se puede leer o está vacío se muestra un mensaje y **Nueva partida** sigue disponible para reintentar. |
| `historial.txt` | `nombre,palabra,resultado,errores` (ej. `Sara,palabra,Victoria,2`) | Se agrega **una sola línea** al terminar cada partida, abriendo el archivo en modo *append* para conservar las anteriores. Si falla el guardado se informa el error y el resultado sigue visible. |

## Estructura (MVC)

```
src/main/java/co/edu/univalle/poe/mvc/
├── Main.java / Launcher.java      # arranque JavaFX: carga la vista y conecta el teclado
├── model/                         # reglas del juego y archivos (sin JavaFX)
│   ├── Palabra.java               # palabra secreta: ocurrencias, máscara, ¿completa?
│   ├── Partida.java               # estado: jugador, letras probadas, errores, Estado
│   ├── ResultadoJugada.java       # ACIERTO | FALLO | REPETIDA | INVALIDA | PARTIDA_TERMINADA
│   ├── RegistroHistorial.java     # una línea de historial.txt
│   ├── GestorArchivos.java        # lee palabras.txt, agrega/lee historial.txt
│   └── ArchivoException.java      # error de archivo con mensaje para el usuario
└── controller/
    └── HangmanController.java     # eventos de la vista → modelo → actualiza controles
src/main/resources/co/edu/univalle/poe/mvc/view/
└── inicial.fxml                   # vista (según el boceto del enunciado)
```

- **Modelo** no importa nada de JavaFX; se puede probar con JUnit.
- **Vista** es el FXML: casillas (`Label` dentro de `hboxPalabraSecreta`), estado,
  intentos y mensajes.
- **Controlador** traduce eventos (botones y teclado) en llamadas al modelo y copia
  el estado del modelo a los controles.

### Representación del estado

- **Palabra:** `Palabra` guarda la palabra como `String` en minúsculas.
- **Letras probadas:** `Set<Character>` en `Partida` (aciertos y fallos). Sirve para
  detectar repetidas y para saber qué casillas mostrar.
- **Intentos:** `Partida` cuenta `errores`; los intentos restantes son `6 - errores`.

### Recorrido de una tecla (p. ej. «a»)

1. `Main.start` llama `controller.configurarTeclado(scene)`, que registra un
   **filtro `KEY_TYPED`** en la escena (se ejecuta antes que el `TextField`, por eso la
   letra no se escribe en el campo de nombre).
2. `HangmanController.onTeclaPulsada` toma `event.getCharacter()`, consume el evento y
   llama `procesarJugada("a")`.
3. `Partida.intentarLetra("a")` valida la letra, la agrega a `letrasProbadas`, consulta
   `Palabra.contiene/ocurrencias`, actualiza `errores`/`estado` y devuelve un
   `ResultadoJugada`.
4. El controlador escribe el mensaje en `lblMensaje` y `actualizarVista()` recorre las
   casillas mostrando las letras para las que `Partida.estaDescubierta(i)` es verdadero
   y actualiza `lblIntentos`.

### ¿Por qué el historial se guarda una sola vez?

`Partida.intentarLetra` devuelve `terminoPartida = true` **solo en la jugada que cambia
el estado de `EN_CURSO` a `VICTORIA`/`DERROTA`**. Después, cualquier tecla devuelve
`PARTIDA_TERMINADA` (y el controlador ni siquiera la procesa). El controlador llama
`GestorArchivos.guardarPartida` únicamente cuando `terminoPartida` es verdadero, y
*Ver historial* solo lee el archivo.

## Pruebas

```bash
./mvnw test
```

34 pruebas JUnit 5 sobre el modelo (`src/test/java/.../model/`), que cubren los
escenarios de la matriz de pruebas del enunciado:

| Escenario del enunciado | Pruebas |
|---|---|
| Palabra con letra repetida: se revelan todas las posiciones | `PartidaTest.revelaTodasLasPosiciones`, `GestorArchivosTest.unaSolaPalabra` |
| Letra incorrecta, letra repetida, dato inválido (contador antes/después) | `falloDescuentaIntento`, `falloRepetidoNoDescuenta`, `aciertoRepetido`, `datoInvalido` |
| Victoria, derrota al 6.º error, teclas después del resultado | `victoria`, `derrota`, `noProcesaTrasTerminar`, `partidaCompletaSeGuardaUnaVez` |
| Dos partidas en historial, se conserva la primera; historial inexistente | `dosPartidasConservaAnteriores`, `leerNoDuplica`, `historialInexistente` |
| Nombre vacío / con coma; `palabras.txt` ausente, vacío o inaccesible; fallo al escribir historial | `nombreVacio`, `nombreConComa`, `palabrasAusente`, `palabrasVacio`, `palabrasInaccesible`, `reintentar`, `falloAlGuardar` |

Para la prueba manual con una sola palabra basta con dejar temporalmente una línea
(p. ej. `palabra`) en `palabras.txt`. Para simular un fallo al guardar el historial se
puede crear una **carpeta** llamada `historial.txt` en la raíz del proyecto.
