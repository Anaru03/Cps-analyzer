<script setup>
import { ref } from 'vue'

const archivo = ref(null)
const nombreArchivo = ref('')
const codigo = ref('')
const resultado = ref(null)
const cargando = ref(false)
const errorAplicacion = ref('')

const seleccionarArchivo = async (event) => {
  const seleccionado = event.target.files[0]

  resultado.value = null
  errorAplicacion.value = ''

  if (!seleccionado) {
    return
  }

  if (!seleccionado.name.toLowerCase().endsWith('.cps')) {
    archivo.value = null
    nombreArchivo.value = ''
    codigo.value = ''
    errorAplicacion.value = 'El archivo seleccionado debe tener extensión .cps.'
    event.target.value = ''
    return
  }

  archivo.value = seleccionado
  nombreArchivo.value = seleccionado.name

  try {
    codigo.value = await seleccionado.text()
  } catch {
    errorAplicacion.value = 'No fue posible leer el archivo seleccionado.'
  }
}

const analizar = async () => {
  errorAplicacion.value = ''
  resultado.value = null

  if (!archivo.value) {
    errorAplicacion.value = 'Selecciona un archivo .cps antes de analizar.'
    return
  }

  if (!codigo.value.trim()) {
    errorAplicacion.value = 'El archivo seleccionado está vacío.'
    return
  }

  cargando.value = true

  try {
    const response = await fetch('http://localhost:8080/api/analizar', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        codigo: codigo.value
      })
    })

    if (!response.ok) {
      throw new Error('Error al comunicarse con el servidor.')
    }

    resultado.value = await response.json()
  } catch (error) {
    errorAplicacion.value =
      'No fue posible realizar el análisis. Verifica que el servidor esté funcionando.'
  } finally {
    cargando.value = false
  }
}
</script>

<template>
  <main class="app">

    <header>
      <p class="eyebrow">Construcción de Compiladores</p>
      <h1>Compiscript Analyzer</h1>
      <p>Analizador léxico y sintáctico para archivos .cps</p>
    </header>

    <section class="card">
      <h2>Archivo fuente</h2>

      <div class="file-section">
        <label class="file-button">
          Seleccionar archivo
          <input
            type="file"
            accept=".cps"
            @change="seleccionarArchivo"
          />
        </label>

        <span v-if="nombreArchivo">
          {{ nombreArchivo }}
        </span>

        <span v-else class="empty-file">
          Ningún archivo seleccionado
        </span>
      </div>

      <button
        class="analyze-button"
        :disabled="cargando"
        @click="analizar"
      >
        {{ cargando ? 'Analizando...' : 'Analizar archivo' }}
      </button>

      <p v-if="errorAplicacion" class="application-error">
        {{ errorAplicacion }}
      </p>
    </section>

    <section
      v-if="resultado"
      class="card"
    >
      <div class="result-header">
        <h2>Resultados</h2>

        <div class="counters">
          <span>
            Léxicos: {{ resultado.erroresLexicos }}
          </span>

          <span>
            Sintácticos: {{ resultado.erroresSintacticos }}
          </span>
        </div>
      </div>

      <div
        v-if="resultado.exitoso"
        class="success"
      >
        <strong>✓ Análisis completado correctamente</strong>

        <p>
          No se encontraron errores léxicos ni sintácticos.
        </p>
      </div>

      <div v-else class="table-container">
        <table>
          <thead>
            <tr>
              <th>Tipo</th>
              <th>Línea</th>
              <th>Columna</th>
              <th>Símbolo</th>
              <th>Descripción</th>
            </tr>
          </thead>

          <tbody>
            <tr
              v-for="(error, index) in resultado.errores"
              :key="index"
            >
              <td>
                <span
                  class="badge"
                  :class="error.tipo.toLowerCase()"
                >
                  {{ error.tipo }}
                </span>
              </td>

              <td>{{ error.linea }}</td>

              <td>{{ error.columna }}</td>

              <td>
                <code>{{ error.simbolo }}</code>
              </td>

              <td>{{ error.descripcion }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

  </main>
</template>