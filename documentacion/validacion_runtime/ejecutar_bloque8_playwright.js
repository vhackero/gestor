/*
 * Uso: BASE_URL=https://qa.example USUARIO_PRUEBA=... CONTRASENA_PRUEBA=...
 *      node ejecutar_bloque8_playwright.js B8-A01
 * Requiere `npm i -D playwright` fuera del WAR. No persiste credenciales.
 */
const { chromium, devices } = require('playwright');
const fs = require('fs');
const path = require('path');

const caso = process.argv[2];
const baseUrl = process.env.BASE_URL;
const usuario = process.env.USUARIO_PRUEBA;
const contrasena = process.env.CONTRASENA_PRUEBA;
if (!caso || !baseUrl || !usuario || !contrasena) throw new Error('Defina caso, BASE_URL, USUARIO_PRUEBA y CONTRASENA_PRUEBA.');

const salida = path.resolve(__dirname, 'salida');
fs.mkdirSync(salida, { recursive: true });
const selectoresSensibles = ['.asistente-context-strip', '[data-pii]', '.nombre-estudiante', '.matricula-estudiante', '.curp', '.correo'];
async function ocultarPII(page) {
  return page.evaluate((selectores) => {
    let encontrados = 0;
    selectores.forEach((selector) => document.querySelectorAll(selector).forEach((nodo) => {
      nodo.style.visibility = 'hidden'; encontrados += 1;
    }));
    return encontrados > 0;
  }, selectoresSensibles);
}
async function capturar(page, pantalla, tipo) {
  if (!await ocultarPII(page)) throw new Error('No se pudieron ocultar datos personales; captura descartada.');
  await page.screenshot({ path: path.join(salida, `CASO-${caso}_${pantalla}_${tipo}.png`), fullPage: true });
}
async function validarDom(page, pantalla) {
  const texto = await page.locator('body').innerText();
  return { caso, pantalla, esperado: 'Sin datos personales y resultado V2 visible', obtenido: texto.includes('ESCENARIO DE PRUEBA') ? 'Escenario visible' : 'Resultado real o escenario no configurado', conforme: !/Matrícula:|CURP:|Correo:/i.test(texto) };
}
(async () => {
  const navegador = await chromium.launch({ headless: true });
  const variantes = [{ nombre: 'escritorio', contexto: { viewport: { width: 1366, height: 768 } } }, { nombre: 'movil', contexto: devices['iPhone 13'] }];
  const resultados = [];
  for (const variante of variantes) {
    const contexto = await navegador.newContext(variante.contexto);
    const page = await contexto.newPage();
    await page.goto(baseUrl, { waitUntil: 'networkidle' });
    await page.locator('input[type="text"],input[name*="user" i]').first().fill(usuario);
    await page.locator('input[type="password"]').first().fill(contrasena);
    await page.locator('button[type="submit"],input[type="submit"]').first().click();
    await page.waitForLoadState('networkidle');
    for (const pantalla of ['Mapa', 'Asistente', 'Simulador', 'AsistenteVirtual']) {
      resultados.push(await validarDom(page, pantalla));
      await capturar(page, pantalla, variante.nombre);
    }
    await contexto.close();
  }
  fs.writeFileSync(path.join(salida, `CASO-${caso}_resultado.json`), JSON.stringify(resultados, null, 2));
  await navegador.close();
})().catch((error) => { console.error(error.message); process.exitCode = 1; });
