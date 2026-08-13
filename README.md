# Compiscript Analyzer

Herramienta para el análisis léxico y sintáctico de programas escritos en Compiscript, desarrollada para el Laboratorio 01 - Uso de herramienta generadora de analizadores léxicos y sintácticos del curso de Construcción de Compiladores.

El proyecto utiliza ANTLR 4 para generar el analizador léxico y sintáctico, Java + Spring Boot para la integración y exposición de los analizadores mediante una API REST, y Vue.js para la interfaz gráfica.

---

## Características

La aplicación permite:

- Seleccionar archivos con extensión `.cps`.
- Realizar análisis léxico mediante ANTLR.
- Realizar análisis sintáctico mediante ANTLR.
- Detectar múltiples errores en una misma ejecución.
- Continuar el análisis después de encontrar errores.
- Mostrar errores léxicos y sintácticos de forma clara.
- Indicar línea y columna del error.
- Mostrar el lexema o token relacionado.
- Mostrar una descripción del error en español.
- Indicar cuando un archivo no contiene errores.
- Visualizar los resultados desde una interfaz gráfica desarrollada en Vue.

---

## Tecnologías utilizadas

### Backend

- Java 17+
- Maven 3.9+
- ANTLR 4.13.2
- Spring Boot

### Frontend

- Vue.js
- Vite
- JavaScript
- HTML
- CSS

### Pruebas

- JUnit 5
- Archivos `.cps` de prueba

---

## Arquitectura

La aplicación está dividida en tres componentes principales:

```text
                  ┌────────────────────┐
                  │    Frontend Vue    │
                  │   localhost:5173   │
                  └─────────┬──────────┘
                            │
                            │ HTTP / JSON
                            ▼
                  ┌────────────────────┐
                  │  API Spring Boot   │
                  │   localhost:8080   │
                  └─────────┬──────────┘
                            │
                  ┌─────────┴─────────┐
                  ▼                   ▼
         ┌────────────────┐   ┌────────────────┐
         │     Lexer      │   │     Parser     │
         │     ANTLR      │   │     ANTLR      │
         └────────────────┘   └────────────────┘
```

El frontend lee el contenido del archivo `.cps` seleccionado y lo envía a la API.

La API ejecuta el analizador léxico y el analizador sintáctico y devuelve los errores encontrados en formato JSON.

---

# Instalación y ejecución

Para utilizar la aplicación es necesario ejecutar el **backend** y el **frontend** simultáneamente.

## Requisitos

Antes de ejecutar el proyecto se debe tener instalado:

- JDK 17 o superior
- Maven 3.9 o superior
- Node.js
- npm

Las instalaciones pueden comprobarse con:

```bash
java -version
mvn -version
node -v
npm -v
```

---

# Backend

El backend contiene los analizadores generados con ANTLR y la API REST desarrollada con Spring Boot.

Desde la raíz del proyecto:

```bash
mvn clean compile
```

Para ejecutar las pruebas automatizadas:

```bash
mvn test
```

Para iniciar el servidor:

```bash
mvn spring-boot:run
```

El backend estará disponible en:

```text
http://localhost:8080
```

## Verificar el backend

Con el servidor ejecutándose, abrir:

```text
http://localhost:8080/api/health
```

La respuesta esperada es:

```text
Compiscript Analyzer funcionando
```

---

# Frontend

El frontend está desarrollado utilizando Vue.js y Vite.

Abrir una **segunda terminal** y entrar a:

```bash
cd frontend
```

La primera vez que se ejecute el proyecto, instalar las dependencias:

```bash
npm install
```

Después iniciar el servidor de desarrollo:

```bash
npm run dev
```

El frontend estará disponible en:

```text
http://localhost:5173
```

Abrir esa dirección en el navegador.

---

# Ejecución completa

La aplicación requiere dos terminales.

### Terminal 1 - Backend

Desde la raíz:

```bash
mvn spring-boot:run
```

Disponible en:

```text
http://localhost:8080
```

### Terminal 2 - Frontend

```bash
cd frontend
npm install
npm run dev
```

Disponible en:

```text
http://localhost:5173
```

Después abrir en el navegador:

```text
http://localhost:5173
```

---

# API REST

La comunicación entre Vue y los analizadores se realiza mediante la API REST.

## Verificar estado

```http
GET /api/health
```

Respuesta:

```text
Compiscript Analyzer funcionando
```

## Analizar código

```http
POST /api/analizar
```

Ejemplo de solicitud:

```json
{
  "codigo": "let a: integer = 10;"
}
```

Ejemplo de respuesta correcta:

```json
{
  "exitoso": true,
  "erroresLexicos": 0,
  "erroresSintacticos": 0,
  "errores": []
}
```

Cuando existen errores:

```json
{
  "exitoso": false,
  "erroresLexicos": 1,
  "erroresSintacticos": 0,
  "errores": [
    {
      "tipo": "LEXICO",
      "linea": 2,
      "columna": 1,
      "simbolo": "&",
      "descripcion": "Carácter o lexema no reconocido: '&'."
    }
  ]
}
```

---

# Uso de la interfaz

1. Ejecutar el backend.
2. Ejecutar el frontend.
3. Abrir `http://localhost:5173`.
4. Presionar **Seleccionar archivo**.
5. Seleccionar un archivo con extensión `.cps`.
6. Presionar **Analizar archivo**.
7. Revisar los resultados.

Si el archivo es correcto, la aplicación mostrará:

```text
Análisis completado correctamente.

No se encontraron errores léxicos ni sintácticos.
```

Si existen errores, se mostrará una tabla con:

| Campo | Descripción |
|---|---|
| Tipo | Léxico o sintáctico |
| Línea | Línea donde se encontró el error |
| Columna | Columna donde se encontró el error |
| Símbolo | Lexema o token relacionado |
| Descripción | Explicación del error |

---

# Archivos de prueba

En `ejemplos/` se incluyen archivos `.cps` para probar diferentes escenarios:

| Archivo | Propósito |
|---|---|
| `archivo_correcto.cps` | Programa sin errores |
| `error_lexico1.cps` | Prueba de error léxico |
| `error_lexico2.cps` | Prueba de múltiples errores léxicos |
| `error_parser1.cps` | Prueba de errores sintácticos |
| `error_parser2.cps` | Prueba adicional del parser |
| `varios_errores.cps` | Prueba de recuperación ante múltiples errores |
| `baja_correcto.cps` | Complejidad baja sin errores |
| `baja_errores_lexicos.cps` | Complejidad baja con al menos tres errores léxicos |
| `baja_errores_sintacticos.cps` | Complejidad baja con al menos tres errores sintácticos |
| `baja_errores_mixtos.cps` | Complejidad baja con errores léxicos y sintácticos |
| `media_correcto.cps` | Complejidad media sin errores |
| `media_errores_lexicos.cps` | Complejidad media con al menos tres errores léxicos |
| `media_errores_sintacticos.cps` | Complejidad media con al menos tres errores sintácticos |
| `media_errores_mixtos.cps` | Complejidad media con errores léxicos y sintácticos |
---

# Pruebas automatizadas

Para ejecutar todas las pruebas:

```bash
mvn clean test
```

Maven generará nuevamente los analizadores necesarios y ejecutará las pruebas configuradas con JUnit.

---

# Documentación

La documentación adicional de los módulos se encuentra en:

```text
docs/
```

La documentación específica del analizador léxico se encuentra en:

```text
docs/LEXER.md
```

---

# Flujo de análisis

```text
Archivo .cps
     │
     ▼
Frontend Vue
     │
     │ POST /api/analizar
     ▼
API Spring Boot
     │
     ├──────────────► Analizador Léxico
     │
     └──────────────► Analizador Sintáctico
                            │
                            ▼
                    Errores encontrados
                            │
                            ▼
                       Respuesta JSON
                            │
                            ▼
                       Frontend Vue
                            │
                            ▼
                   Resultados al usuario
```
---
# Video de demostración

🎥 **Video:** [Laboratorio 01 - Analizador Léxico y Sintáctico de Compiscript](https://youtu.be/2B9hDcolhgA)

---

# **Integrantes**  
- Ruth de León - [Anaru03](https://github.com/Anaru03) 
- Alejandro Antón - [Anton17303](https://github.com/Anton17303) 
- Jorge López - [Jorge162017](https://github.com/Jorge162017) 

Universidad del Valle de Guatemala
