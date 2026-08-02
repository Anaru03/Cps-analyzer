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

Los compañeros pueden desarrollar el Parser y la GUI sin depender de la consola:
la integración debe realizarse mediante clases de servicio similares a
`AnalizadorLexico` y objetos de resultado inmutables.

## Requisitos y ejecución

- JDK 17 o superior
- Maven 3.9 o superior

```bash
mvn clean test
mvn exec:java -Dexec.args="ejemplos/archivo_correcto.cps"
mvn exec:java -Dexec.args="ejemplos/error_lexico1.cps"
```

La documentación específica del módulo de Jorge está en
[`docs/LEXER.md`](docs/LEXER.md).
