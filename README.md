# ISO2-2026-GrupoC.04-Testing-P1

**Problema 1 – Cálculo de la tarifa de un aparcamiento**

| Paso | Responsable |
|------|-------------|
| Paso 1 – Implementación del programa | Pareja 1 |
| Paso 2 – Diseño de casos de prueba (ejercicio teórico) | Pareja 2 |
| Paso 3 – Implementación de pruebas jUnit (prácticas de laboratorio) | Pareja 3 |

## Compilar y ejecutar

Requiere Java 17 y Maven.

```
mvn compile exec:java
```

El programa pide por teclado la fecha y hora de entrada y la de salida
(formato `dd/MM/yyyy HH:mm`) y muestra el coste total de la estancia en euros.
Si una fecha no tiene formato válido la vuelve a pedir. Si la salida es anterior
a la entrada muestra un mensaje de error.

Para ejecutar las pruebas (Paso 3): `mvn test`

## Estructura

```
com.ejemplo.parking
├── dominio                      (lógica de negocio, sin dependencias de la interfaz)
│   ├── Estancia                 fechas de entrada y salida, inmutable, valida en el constructor
│   ├── Parking                  cálculo de la tarifa  ← método a probar: calcularCoste()
│   └── EstanciaInvalidaException
├── ui                           (interfaz de línea de comandos)
│   └── Consola                  lectura de teclado y escritura en pantalla (o flujos inyectados)
└── Main                         composición de objetos y flujo del programa
```

- **S**: cada clase tiene una única responsabilidad (validar la estancia, calcular la tarifa, leer/escribir en consola, componer el programa).
- **Dominio desacoplado de la interfaz**: `dominio` no importa nada de `ui`; `Parking` no lee ni escribe por pantalla.
- **Pruebas sin teclado**: `Consola` admite flujos de entrada/salida inyectados por constructor, y `Main.ejecutar` recibe sus dependencias por parámetro, así que se puede simular una sesión completa.

## Reglas de negocio y decisiones de diseño

### Tarifa
| Concepto | Valor |
|---|---|
| Minutos gratuitos | 30 (solo al comienzo de la estancia) |
| Precio por minuto | 0,05 € |
| Tope por día | 20,00 € |

### Datos de entrada válidos
| Variable | Tipo | Condición | Si no se cumple |
|---|---|---|---|
| entrada | `LocalDateTime` | no nula | `EstanciaInvalidaException` |
| salida | `LocalDateTime` | no nula y no anterior a la entrada | `EstanciaInvalidaException` |

La validación se hace en el constructor de `Estancia`, de modo que no puede existir una estancia inválida.

### Cálculo del coste
1. Se obtiene la duración en minutos completos entre entrada y salida (`Duration.toMinutes()`).
2. La estancia se divide en **bloques de 24 horas contados desde la entrada** (no días naturales); el último bloque puede ser parcial.
3. En el **primer bloque** se descuentan los 30 minutos gratuitos (mínimo 0 minutos cobrables).
4. En los **bloques siguientes** no hay minutos gratuitos: se cobran todos los minutos.
5. El coste de cada bloque es `minutos cobrables × 0,05 €`, con un máximo de 20,00 € por bloque.
6. El coste total es la suma de los bloques.

### Casos límite destacables
- Salida = entrada (duración 0): coste 0,00 €.
- Duración ≤ 30 min: coste 0,00 €. Con 31 min: 0,05 €.
- Primer bloque: el tope de 20 € se alcanza a los 430 min (400 min cobrables); a partir de ahí no sube.
- Estancia de exactamente 24 h: 20,00 €. Con 24 h y 1 min: 20,05 € (el minuto extra abre un segundo bloque sin minutos gratuitos).
- Estancia de 48 h: 40,00 €.
- Salida anterior a la entrada, o alguna fecha nula: `EstanciaInvalidaException`.
- Los segundos no existen en la entrada (formato `HH:mm`); si se usara la API con segundos, se descartan los segundos incompletos.

### Pseudocódigo de `Parking.calcularCoste`
```
si entrada == null O salida == null → lanzar EstanciaInvalidaException
si salida < entrada → lanzar EstanciaInvalidaException

minutosRestantes ← minutos entre entrada y salida
total ← 0,00
primerDia ← verdadero

mientras minutosRestantes > 0:
    minutosDelDia ← mínimo(minutosRestantes, 1440)
    si primerDia → cobrables ← máximo(0, minutosDelDia - 30)
    si no        → cobrables ← minutosDelDia
    total ← total + mínimo(cobrables × 0,05, 20,00)
    minutosRestantes ← minutosRestantes - minutosDelDia
    primerDia ← falso

devolver total
```
