/*
 * Ejecución: BASE_URL=https://qa.example CASOS_BLOQUE8=B8-C01,B8-C01-AUSENTE \
 * B8_C01_USUARIO=... B8_C01_CONTRASENA=... node ejecutar_bloque8_playwright.js
 *
 * Las credenciales sólo viven en el entorno de la terminal. Los resultados y
 * capturas usan alias; se descarta cualquier captura si un [data-pii] sigue visible.
 */
const { chromium, devices } = require('playwright');
const fs = require('fs');
const path = require('path');

const baseUrl = process.env.BASE_URL;
const ids = (process.env.CASOS_BLOQUE8 || process.argv.slice(2).join(',')).split(',').map(v => v.trim()).filter(Boolean);
const esperadosPath = process.env.VALORES_ESPERADOS_BLOQUE8 || path.join(__dirname, 'valores-esperados-bloque8.json');
if (!baseUrl || !ids.length) throw new Error('Defina BASE_URL y CASOS_BLOQUE8 (o los IDs como argumentos).');
if (!fs.existsSync(esperadosPath)) throw new Error(`No existe ${esperadosPath}.`);
const esperados = JSON.parse(fs.readFileSync(esperadosPath, 'utf8')).casos || [];
const salida = path.resolve(__dirname, 'salida');
fs.mkdirSync(salida, { recursive: true });

function claveEntorno(id) { return id.replace(/[^A-Za-z0-9]/g, '_').toUpperCase(); }
function casoEsperado(id) {
  const caso = esperados.find(valor => valor.id === id);
  if (!caso) throw new Error(`No hay valores esperados para ${id}.`);
  return caso;
}
async function ocultarYVerificarPii(page) {
  const estado = await page.evaluate(() => {
    const nodos = Array.from(document.querySelectorAll('[data-pii]'));
    nodos.forEach(nodo => {
      nodo.dataset.runtimePiiOculto = 'true';
      nodo.style.setProperty('visibility', 'hidden', 'important');
      nodo.style.setProperty('display', 'none', 'important');
    });
    return nodos.map(nodo => ({ tipo: nodo.getAttribute('data-pii'), visible: (() => {
      const estilo = window.getComputedStyle(nodo);
      const rect = nodo.getBoundingClientRect();
      return estilo.display !== 'none' && estilo.visibility !== 'hidden' && rect.width > 0 && rect.height > 0;
    })() }));
  });
  const visibles = estado.filter(valor => valor.visible);
  if (visibles.length) throw new Error(`Captura descartada: PII visible (${visibles.map(v => v.tipo).join(', ')}).`);
}
function atributo(elemento, nombre) { return elemento.getAttribute(nombre) || ''; }
async function contratoPagina(page) {
  return page.evaluate(() => {
    const evaluacion = document.querySelector('[data-v2-evaluacion]') || document.querySelector('[data-v2-consumidor="asistente-virtual"]');
    const datos = evaluacion ? {
      adeudosVigentes: evaluacion.getAttribute('data-v2-adeudos-vigentes') || '',
      adeudosEnRevision: evaluacion.getAttribute('data-v2-adeudos-en-revision') || '',
      resultadosReprobatorios: evaluacion.getAttribute('data-v2-resultados-reprobatorios') || '',
      semestreReferencia: evaluacion.getAttribute('data-v2-semestre-referencia') || '',
      avisos: evaluacion.getAttribute('data-v2-avisos') || '',
      supuestosG1G2: evaluacion.getAttribute('data-v2-supuestos-g1-g2') || ''
    } : {};
    const uds = Array.from(document.querySelectorAll('[data-v2-ud="true"]')).map(nodo => ({
      clave: nodo.getAttribute('data-v2-clave') || '', decision: nodo.getAttribute('data-v2-decision') || '',
      motivo: nodo.getAttribute('data-v2-motivo') || '', oportunidadesConsumidas: nodo.getAttribute('data-v2-oportunidades-consumidas') || '',
      oportunidadesEnCurso: nodo.getAttribute('data-v2-oportunidades-en-curso') || '', oportunidadesDisponibles: nodo.getAttribute('data-v2-oportunidades-disponibles') || '',
      recursamientos: nodo.getAttribute('data-v2-recursamientos') || '', estado81: nodo.getAttribute('data-v2-estado-8-1') || ''
    })).filter(ud => ud.clave);
    return { evaluacion: datos, uds };
  });
}
function comparar(esperado, obtenido) {
  const diferencias = [];
  Object.keys(esperado.evaluacion || {}).forEach(campo => {
    if (String(esperado.evaluacion[campo]) !== String(obtenido.evaluacion[campo] || '')) diferencias.push(`evaluacion.${campo}`);
  });
  Object.keys(esperado.uds || {}).forEach(clave => {
    const actual = obtenido.uds.find(ud => ud.clave === clave);
    if (!actual) { diferencias.push(`ud.${clave}:ausente`); return; }
    Object.keys(esperado.uds[clave]).forEach(campo => {
      if (String(esperado.uds[clave][campo]) !== String(actual[campo] || '')) diferencias.push(`ud.${clave}.${campo}`);
    });
  });
  return diferencias;
}
async function abrirMapa(page) {
  await page.getByText(/Mapa curricular dinámico/i).first().click();
  await page.waitForLoadState('networkidle');
}
async function abrirHistorial(page) {
  const historial = page.getByText(/^Historial académico$/i).first();
  if (await historial.count()) {
    await historial.click();
    await page.waitForLoadState('networkidle');
  }
}
async function abrirAsistente(page) {
  await page.getByText(/Asistente de inscripción|Asistente curricular/i).first().click();
  await page.waitForLoadState('networkidle');
}
async function abrirPestana(page, titulo) {
  const tab = page.getByRole('tab', { name: titulo });
  if (await tab.count()) await tab.click();
  else await page.getByText(titulo, { exact: true }).first().click();
  await page.waitForTimeout(250);
}
async function registrar(page, caso, pantalla, dispositivo) {
  await ocultarYVerificarPii(page);
  const obtenido = await contratoPagina(page);
  const diferencias = comparar(caso.esperado || { evaluacion: {}, uds: {} }, obtenido);
  const textos = (caso.esperado || {}).textos || {};
  if (pantalla === 'Simulador') {
    const contenido = await page.locator('body').innerText();
    (textos.simulador || []).forEach(texto => {
      if (!contenido.includes(texto)) diferencias.push(`texto.simulador:ausente:${texto}`);
    });
    (textos.prohibidos || []).forEach(texto => {
      if (contenido.includes(texto)) diferencias.push(`texto.simulador:prohibido:${texto}`);
    });
  }
  const contenido = await page.locator('body').innerText();

  // Los controles de texto largo no deben cortar su etiqueta en escritorio ni móvil.
  const desbordados = await page.locator('.historial-action-button, .malla-side-action, .hub-subcard .btn, .ui-datatable .ui-inputfield.historial-filter-input').evaluateAll(nodos =>
    nodos.filter(nodo => nodo.scrollHeight > nodo.clientHeight || nodo.scrollWidth > nodo.clientWidth)
      .map(nodo => (nodo.textContent || '').trim()));
  desbordados.forEach(texto => diferencias.push(`control.recortado:${texto}`));
  const filtrosHistorial = await page.locator('.ui-datatable .ui-inputfield.historial-filter-input').evaluateAll(nodos =>
    nodos.filter(nodo => {
      const ancho = parseFloat(window.getComputedStyle(nodo).width);
      return (window.innerWidth > 767 && ancho < 352) || nodo.scrollWidth > nodo.clientWidth;
    }).map(nodo => nodo.getAttribute('placeholder') || 'filtro-historial'));
  filtrosHistorial.forEach(texto => diferencias.push(`filtro.historial.recortado:${texto}`));
  const textoInterno = /\bUDs\b|\(es\)|\bRN-\d|\b[A-Z]{3,}_[A-Z_]+\b|Estudiante\s+(regular|irregular)\b/;
  if (textoInterno.test(contenido)) diferencias.push('texto.interno_o_generico_visible');
  const captura = `CASO-${caso.id}_${pantalla}_${dispositivo}.png`;
  await page.screenshot({ path: path.join(salida, captura), fullPage: true });
  return { caso: caso.id, pantalla, dispositivo, esperado: caso.esperado || {}, obtenido, conforme: !diferencias.length, diferencias, captura };
}
async function login(page, usuario, contrasena) {
  await page.goto(baseUrl, { waitUntil: 'networkidle' });
  await page.locator('input[type="text"],input[name*="user" i]').first().fill(usuario);
  await page.locator('input[type="password"]').first().fill(contrasena);
  await page.locator('button[type="submit"],input[type="submit"]').first().click();
  await page.waitForLoadState('networkidle');
}
(async () => {
  const navegador = await chromium.launch({ headless: true });
  const resultados = [];
  for (const id of ids) {
    const caso = casoEsperado(id); const prefijo = claveEntorno(id);
    const usuario = process.env[`${prefijo}_USUARIO`]; const contrasena = process.env[`${prefijo}_CONTRASENA`];
    if (!usuario || !contrasena) throw new Error(`Faltan ${prefijo}_USUARIO o ${prefijo}_CONTRASENA.`);
    for (const variante of [{ nombre: 'escritorio', opciones: { viewport: { width: 1366, height: 768 } } }, { nombre: 'movil', opciones: devices['iPhone 13'] }]) {
      const contexto = await navegador.newContext(variante.opciones); const page = await contexto.newPage();
      await login(page, usuario, contrasena);
      await abrirHistorial(page); resultados.push(await registrar(page, caso, 'HistorialAcademico', variante.nombre));
      await abrirMapa(page); resultados.push(await registrar(page, caso, 'Malla', variante.nombre));
      await abrirAsistente(page);
      resultados.push(await registrar(page, caso, 'SituacionAcademica', variante.nombre));
      await abrirPestana(page, 'UD prioritarias'); resultados.push(await registrar(page, caso, 'UdPrioritarias', variante.nombre));
      await abrirPestana(page, 'Expectativa de logro'); resultados.push(await registrar(page, caso, 'ExpectativaLogro', variante.nombre));
      await abrirPestana(page, 'Proyección de carga académica'); resultados.push(await registrar(page, caso, 'ProyeccionCarga', variante.nombre));
      await abrirPestana(page, 'Simulador'); resultados.push(await registrar(page, caso, 'Simulador', variante.nombre));
      const panel = page.locator('[data-v2-consumidor="asistente-virtual"]');
      if (await panel.count()) resultados.push(await registrar(page, caso, 'AsistenteVirtual', variante.nombre));
      await contexto.close();
    }
  }
  const fecha = new Date().toISOString().slice(0, 10).replace(/-/g, '');
  const markdown = [`# Resultado runtime Bloque 8 ${fecha}`, '', '| Caso | Pantalla | Dispositivo | Conforme | Captura | Diferencias |', '|---|---|---|---|---|---|'];
  resultados.forEach(r => markdown.push(`| ${r.caso} | ${r.pantalla} | ${r.dispositivo} | ${r.conforme ? 'Sí' : 'No'} | ${r.captura} | ${r.diferencias.join(', ') || 'Ninguna'} |`));
  fs.writeFileSync(path.join(salida, `RESULTADO_RUNTIME_BLOQUE8_${fecha}.md`), markdown.join('\n'));
  fs.writeFileSync(path.join(salida, `RESULTADO_RUNTIME_BLOQUE8_${fecha}.json`), JSON.stringify(resultados, null, 2));
  await navegador.close();
  if (resultados.some(r => !r.conforme)) process.exitCode = 2;
})().catch(error => { console.error(error.stack || error.message); process.exitCode = 1; });
