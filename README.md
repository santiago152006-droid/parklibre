# Parqueadero ParkLibre

**Programación 1 — Parcial tercer corte — Variante 1**
**Estudiante:** Santiago Rodriguez

Aplicación de escritorio en Java (Swing) con persistencia JDBC sobre SQLite para el parqueadero
ParkLibre: recibe carros, motos y bicicletas, cobra al salir según el tipo y ofrece lavado a carros y motos.

---

## Cómo ejecutarla en Visual Studio Code

1. Instale un **JDK 17 o superior** (recomendado JDK 21) y en VS Code la extensión **Extension Pack for Java**.
2. **File → Open Folder…** y abra la carpeta `ParkLibre`. Espere a que cargue el proyecto Java (barra inferior).
   El driver `lib/sqlite-jdbc-3.46.1.3.jar` ya está agregado en `.vscode/settings.json`.
3. Vaya a **Run and Debug** (`Ctrl+Shift+D`) y elija **ParkLibre (ventana)** → ▶.
   - **Casos de prueba (consola)** ejecuta los 8 casos del enunciado y verifica los valores (usa otra base de datos).

La base de datos `parklibre.db` se crea sola en la carpeta del proyecto la primera vez; al cerrar y volver a
abrir, los datos siguen ahí.

Desde una terminal (opcional):

```
javac -encoding UTF-8 -d bin -cp "lib/*" src/parklibre/*.java src/parklibre/*/*.java
java -cp "bin;lib/*" parklibre.App        # Windows
java -cp "bin:lib/*" parklibre.App        # Linux / Mac
```

---

## Estructura del proyecto

```
bd/parklibre.sql                    Script de la base de datos (R1)
lib/sqlite-jdbc-3.46.1.3.jar        Driver JDBC de SQLite
src/parklibre/
├── App.java                        Punto de entrada
├── modelo/
│   ├── Vehiculo.java               Clase abstracta: atributos privados, setters con validación, cálculo
│   ├── Carro.java                  extends Vehiculo implements Lavable
│   ├── Moto.java                   extends Vehiculo implements Lavable
│   ├── Bicicleta.java              extends Vehiculo (NO implementa Lavable)
│   ├── Lavable.java                Interface de la variante
│   ├── TipoVehiculo.java           CARRO, MOTO, BICICLETA
│   └── RecaudoPorTipo.java         Resultado de la consulta b)
├── excepciones/                    Una excepción propia por cada validación
├── patron/VehiculoFactory.java     Patrón Factory Method (R11)
├── persistencia/
│   ├── ConexionBD.java             Clase de conexión (R2)
│   ├── VehiculoDAO.java            Interfaz DAO (R2)
│   └── VehiculoDAOJdbc.java        Implementación JDBC (R2, R3, R4)
├── servicio/ParqueaderoServicio.java   Reglas de negocio y consultas
├── vista/                          Ventana Swing (R5 a R9)
└── pruebas/CasosDePrueba.java      Verificación de los casos en consola
```

## Base de datos (R1)

`bd/parklibre.sql` crea **2 tablas** con sus llaves:

| Tabla | Llaves | Contenido |
|---|---|---|
| `tipo_vehiculo` | PK `codigo` | Catálogo: CARRO, MOTO, BICICLETA |
| `vehiculo` | PK `id`, FK `tipo` → `tipo_vehiculo(codigo)` | Cada ingreso/salida: identificador, propietario, fecha de ingreso, fecha de salida (NULL mientras está dentro), lavado |

Además: `CHECK` de salida posterior al ingreso e índice único que impide dos registros "dentro" con el mismo
identificador. La aplicación ejecuta las mismas sentencias al iniciar (`ConexionBD.crearTablas()`).

---

## Dónde se cumple cada requisito

| Req. | Cómo se cumple |
|---|---|
| **R1** | `bd/parklibre.sql`: 2 tablas con PK y FK. |
| **R2** | `ConexionBD` (conexión) + interfaz `VehiculoDAO` + `VehiculoDAOJdbc`. Todas las sentencias usan `PreparedStatement`, las conexiones se cierran con try-con-recursos y los `SQLException` se convierten en `PersistenciaException`, que la ventana muestra sin cerrarse. |
| **R3** | `VehiculoDAOJdbc.mapear()` reconstruye cada fila con `VehiculoFactory` → objeto `Carro`, `Moto` o `Bicicleta` (no genérico). Las fechas se guardan al minuto, así el cobro da igual antes y después de guardar (lo verifica `CasosDePrueba`). |
| **R4** | a) `listarDentro()`: vehículos sin salida. b) `listarSalidasDelDia()` + `ParqueaderoServicio.recaudoPorTipo()`: total por tipo según la fecha de salida (cuando se cobra). |
| **R5** | Pestaña **Registros guardados**: tabla con tipo, fechas, parqueo, lavado y total de cada registro. |
| **R6** | Formulario con selector de tipo; el campo **Lavado** solo se habilita para carro y moto; ejemplo de identificador según el tipo. Botón **Registrar nuevo**. |
| **R7** | Al seleccionar una fila se carga en el formulario; se modifica y se guarda con **Guardar cambios** (incluso puede cambiar de tipo). |
| **R8** | **Eliminar** pide confirmación antes de borrar. |
| **R9** | Pestaña **Consulta a)** (botón) y pestaña **Consulta b)** (selector de día + botón), con su resultado en tabla. |
| **R10** | Clase abstracta `Vehiculo` con 3 subclases; atributos privados y setters que validan antes de modificar; cobro por polimorfismo (`calcularCobroParqueo`, `calcularLavado`, sin `instanceof` ni `switch` sobre el tipo); `Lavable` solo en `Carro` y `Moto`; excepciones propias: `IdentificadorInvalidoException`, `SalidaInvalidaException`, `VehiculoYaDentroException`, `PropietarioInvalidoException`, `IngresoInvalidoException`, `FechaInvalidaException` (y `PersistenciaException` para la BD). |
| **R11** | `patron/VehiculoFactory.crearVehiculo(tipo, …)` es la única clase que hace `new Carro/Moto/Bicicleta`. Se usa al registrar y editar desde la ventana (`ParqueaderoServicio`) y al leer de la base de datos (`VehiculoDAOJdbc`). |

### Reglas de cobro implementadas

- Toda fracción de hora se cobra como hora completa.
- **Carro:** $3.000/hora, máximo $25.000 por cada bloque de 24 h. Lavado $15.000.
- **Moto:** $1.500/hora, máximo $12.000 por cada bloque de 24 h. Lavado $8.000.
- **Bicicleta:** primeros 30 minutos gratis; después $500 por hora contada desde el ingreso, sin máximo.
- Más de 24 h: cada bloque completo de 24 h al máximo y las horas restantes con la tarifa, sin superar el máximo.
- Total = parqueo + lavado (si se pidió).

---

## Casos de prueba (desde la ventana)

Las fechas se escriben `aaaa-mm-dd hh:mm`. Para registrar la salida: seleccione la fila y use
**Registrar salida...**, o marque **Salida** en el formulario.

| # | Caso | Resultado esperado |
|---|---|---|
| 1 | Carro `abc123`, 2026-11-20 08:10 → 11:15, con lavado | Se guarda como `ABC123`. 3 h 5 min → 4 h = $12.000 + lavado $15.000 = **$27.000** |
| 2 | Moto `XYZ12D`, 07:00 → 07:40, sin lavado | 40 min → 1 h = **$1.500** |
| 3 | Bicicleta `BIC-0042`, 09:00 → 09:25 y 14:00 → 16:31 | 25 min = **$0**; 2 h 31 min → 3 h = **$1.500** |
| 4 | Carro `DEF456`, 2026-11-20 06:00 → 2026-11-21 14:30, con lavado | 24 h = $25.000 + 8 h 30 min → 9 h = $27.000, tope $25.000 → $50.000 + $15.000 = **$65.000** |
| 5 | Carro con identificador `AB12` | Mensaje **IdentificadorInvalidoException** |
| 6 | Ingresar el carro `DEF456` dos veces sin haber salido | Mensaje **VehiculoYaDentroException** |
| 7 | Salida de la moto a las 06:50 del mismo día | Mensaje **SalidaInvalidaException** |
| 8 | Cerrar y volver a abrir la aplicación | La tabla carga todos los vehículos con su total |

Para el caso 6, registre primero `DEF456` **sin** marcar salida (queda dentro) y luego intente registrarlo otra vez.

Consulta b) con los casos anteriores: **2026-11-20** → Carro $27.000, Moto $1.500, Bicicleta $1.500 (total $30.000);
**2026-11-21** → Carro $65.000.

---

## Subir el proyecto a GitHub

El proyecto ya trae su historial de Git (un commit por cada parte). Para publicarlo:

1. En github.com cree un repositorio **vacío** (sin README), por ejemplo `parklibre`.
2. En la terminal de VS Code, dentro de la carpeta del proyecto:

```
git remote add origin https://github.com/SU_USUARIO/parklibre.git
git push -u origin main
```

Para los siguientes commits configure su nombre y correo de GitHub:

```
git config user.name "Santiago Rodriguez"
git config user.email "santiago152006@egmail.com"
```
