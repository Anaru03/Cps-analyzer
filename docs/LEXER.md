# Analizador léxico de Compiscript

## Funcionamiento

ANTLR lee `Compiscript.g4` durante la fase `generate-sources` de Maven y genera
`CompiscriptLexer` (además del Parser, listener y visitor) dentro de `target/`.
No se versiona código generado: cualquiera puede reconstruirlo con
`mvn generate-sources` o `mvn test`.

`AnalizadorLexico` es la fachada estable que deben usar la interfaz gráfica y el
resto del proyecto. Recibe texto o una ruta `.cps`, crea el Lexer, consume la
entrada completa y devuelve un `ResultadoLexico` con tokens y errores.

## Reglas léxicas

La gramática combinada genera tokens implícitos para:

- Palabras reservadas: `let`, `var`, `const`, `function`, `class`, `if`, `else`,
  `while`, `do`, `for`, `foreach`, `in`, `try`, `catch`, `switch`, `case`,
  `default`, `break`, `continue`, `return`, `print`, `new`, `this`, `null`,
  `true` y `false`.
- Tipos reservados: `boolean`, `integer` y `string`.
- Operadores: asignación, aritméticos, relacionales, igualdad, lógicos y ternario.
- Delimitadores: paréntesis, llaves, corchetes, coma, punto, dos puntos y punto y coma.

Las reglas explícitas al final de la gramática son:

- `Literal`: reconoce enteros (`[0-9]+`) y cadenas entre comillas dobles.
- `Identifier`: inicia con letra o guion bajo y continúa con letras, dígitos o
  guion bajo. Las palabras reservadas ganan por aparecer primero como tokens
  implícitos.
- `WS`: descarta espacios, tabulaciones y saltos de línea.
- `COMMENT`: descarta comentarios desde `//` hasta el final de la línea.
- `MULTILINE_COMMENT`: descarta comentarios entre `/*` y `*/`.

## Errores y recuperación

Si ningún token coincide, `CompiscriptLexer` notifica un error y la estrategia
estándar de ANTLR consume la entrada inválida antes de continuar. El Lexer no se
detiene.

`EscuchadorErroresLexicos` sustituye el listener de consola de ANTLR y registra:

- línea y columna (ambas comienzan en 1);
- lexema inválido;
- descripción inteligible en español.

La aplicación no expone excepciones ni mensajes internos del generador al usuario.
Los casos `error_lexico1.cps` y `error_lexico2.cps` demuestran que se reportan
`@`, `&` y `#` y que los tokens posteriores todavía se reconocen.

## Uso y pruebas

```bash
mvn clean test
mvn exec:java -Dexec.args="ejemplos/archivo_correcto.cps"
mvn exec:java -Dexec.args="ejemplos/error_lexico1.cps"
```

La prueba `reconoceDeclaracionSolicitada` verifica exactamente:

```cps
let edad = 20;
```

y espera los tokens `let`, `Identifier`, `=`, `Literal` y `;`.

