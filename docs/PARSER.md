# Analizador sintáctico de Compiscript

## Funcionamiento

ANTLR genera `CompiscriptParser` a partir de la misma gramática combinada
(`Compiscript.g4`) que produce el Lexer. `AnalizadorSintactico` es la fachada
estable que deben usar la interfaz gráfica y el resto del proyecto: recibe
texto o una ruta `.cps`, arma la cadena `Lexer -> CommonTokenStream ->
CompiscriptParser`, invoca la regla inicial `program` y devuelve un
`ResultadoSintactico` con el árbol de derivación (en texto, formato LISP) y
la lista de errores sintácticos encontrados.

Los errores léxicos no son responsabilidad de este módulo: los reporta
`AnalizadorLexico`. Aquí se silencia el listener de consola del Lexer para que
el análisis sintáctico no dependa de esos mensajes; si el Lexer descarta un
carácter inválido, el Parser simplemente continúa con el siguiente token
reconocido.

## Cómo analiza la gramática

El punto de entrada es `program: statement* EOF`. Cada `statement` cubre una
de las construcciones del lenguaje: declaraciones (`let`/`var`/`const`),
asignaciones, sentencias de control (`if`, `while`, `do-while`, `for`,
`foreach`, `switch`, `try/catch`), `break`/`continue`/`return`, bloques,
funciones y clases.

Las expresiones se resuelven con una cascada de reglas por nivel de
precedencia (de menor a mayor): asignación → ternario → `||` → `&&` →
igualdad → relacional → aditiva → multiplicativa → unaria → primaria. Los
accesos encadenados (`a.b()[0].c`) se resuelven en `leftHandSide` como una
secuencia de sufijos (`suffixOp`: llamada, índice o propiedad) sobre un átomo
inicial (identificador, `new Clase(...)` o `this`). Esto evita ambigüedad y
respeta la precedencia y asociatividad esperadas del lenguaje.

## Errores y recuperación

`AnalizadorSintactico` reemplaza dos piezas del Parser generado:

- **`EstrategiaErroresSintacticos`** (extiende `DefaultErrorStrategy`): la
  recuperación en sí —inserción/eliminación de un solo token, sincronización
  con el conjunto de tokens siguientes válidos (`FOLLOW`), y el modo pánico al
  reingresar a una regla— se conserva exactamente igual que en ANTLR, porque
  es la estrategia estándar y ya evita ciclos infinitos y la explosión de
  errores derivados de uno anterior. Lo único que se sobrescribe es la
  construcción del mensaje: en vez del texto interno de ANTLR (en inglés,
  con nombres de reglas y tokens internos), se arma una oración en español
  que indica qué símbolo se encontró, cuál se esperaba, o cuál falta.
- **`EscuchadorErroresSintacticos`** (reemplaza el `ConsoleErrorListener`):
  captura cada mensaje ya traducido junto con línea, columna (ambas desde 1)
  y el lexema relacionado, y los expone como una lista inmutable de
  `ErrorSintactico`.

Por ejemplo:

- `if a > b { ... }` (falta el `(` de apertura) produce un único error del
  tipo "falta «(» antes de «a»", y el análisis continúa con el resto del
  archivo.
- `let = 10;` (falta el identificador) produce "falta un identificador antes
  de «=»" y el Parser sigue reconociendo el resto de la declaración con
  normalidad.
- `let a = ;` (falta la expresión) produce un solo error porque el `;`
  siguiente ya pertenece al conjunto de sincronización de la regla; el Parser
  no genera errores en cascada para los símbolos posteriores.
- `let x = 5` seguido de `let y = 10` (sin `;`) produce dos errores
  independientes —uno por cada `;` faltante— porque cada declaración se
  recupera antes de continuar con la siguiente sentencia.

El proceso nunca se detiene en el primer error: `program` siempre termina de
consumir la entrada hasta `EOF`, acumulando todos los errores encontrados en
la misma ejecución.

## Uso y pruebas

```bash
mvn clean test
mvn exec:java -Dexec.args="ejemplos/archivo_correcto.cps"
mvn exec:java -Dexec.args="ejemplos/error_parser1.cps"
mvn exec:java -Dexec.args="ejemplos/error_parser2.cps"
mvn exec:java -Dexec.args="ejemplos/varios_errores.cps"
```

- `error_parser1.cps`: falta el `(` de apertura en la condición de un `if`.
- `error_parser2.cps`: falta el identificador en una declaración `let`.
- `varios_errores.cps`: combina varios errores (expresión faltante, `(`
  faltante, tipo de retorno mal ubicado en una función y llave faltante al
  abrir una clase) para evidenciar que el Parser se recupera después de cada
  uno y sigue analizando hasta el final del archivo.

`AnalizadorSintacticoTest` cubre: un programa válido, un error único con
línea/columna/descripción, la recuperación tras un identificador faltante,
la ausencia de cascada de errores derivados de una expresión faltante, la
detección de varios errores independientes en una sola ejecución, y el caso
de un archivo vacío.
