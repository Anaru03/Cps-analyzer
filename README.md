# Cps-analyzer

Base del analizador léxico y sintáctico de Compiscript para el Laboratorio 1 de
Construcción de Compiladores. El proyecto usa Java 17, Maven y ANTLR 4.

## Estructura

```text
src/main/antlr4/     gramática fuente; genera Lexer y Parser
src/main/java/.../
  lexer/             API, tokens y errores léxicos
  cli/               cliente temporal para pruebas
src/test/java/       pruebas automatizadas
ejemplos/            archivos .cps de demostración
docs/                documentación por módulo
```

## Requisitos y ejecución

- JDK 17 o superior
- Maven 3.9 o superior

```bash
mvn clean test
mvn exec:java -Dexec.args="ejemplos/archivo_correcto.cps"
mvn exec:java -Dexec.args="ejemplos/error_lexico1.cps"
```

La documentación específica del módulo del Lexer está en
[`docs/LEXER.md`](docs/LEXER.md).
