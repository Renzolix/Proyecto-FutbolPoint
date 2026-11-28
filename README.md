#  Sistema FutbolPoint — Gestión de Reservas de Canchas

**FutbolPoint** es un sistema informático desarrollado en **Java** para automatizar la gestión de reservas de turnos, administración de canchas de **Fútbol 5 y Fútbol 7**, registro centralizado de clientes y control de caja (señas y liquidación de saldos) en un complejo deportivo.

El proyecto fue diseñado e implementado siguiendo el ciclo de vida clásico de desarrollo de software en **Modelo en Cascada (Waterfall)** para la asignatura **Taller de Tecnología (Comisión A)**.

##  Tabla de Contenidos

1. [Contexto y Metodología](#-contexto-y-metodología)

2. [Requerimientos y Casos de Uso](#-requerimientos-y-casos-de-uso)

3. [Arquitectura del Software](#-arquitectura-del-software)

4. [Modelo de Datos y Ciclo de Vida de una Reserva](#-modelo-de-datos-y-ciclo-de-vida-de-una-reserva)

5. [Reglas de Negocio Implementadas](#-reglas-de-negocio-implementadas)

6. [Instalación, Compilación y Ejecución](#-instalación-compilación-y-ejecución)

7. [Autores](#-autores)

##  Contexto y Metodología

El desarrollo del software responde a la necesidad de reemplazar las planillas manuales en papel de un complejo deportivo, eliminando el solapamiento de turnos, la pérdida de comprobantes de señas y la falta de control sobre la recaudación diaria.

El proyecto se estructuró formalmente en **3 etapas secuenciales**:

* **Etapa 1 — Captura de Requerimientos:** Relevamiento mediante encuesta al administrador (`Doc 1.1`) y especificación de casos de uso (`Doc 1.2`).

* **Etapa 2 — Análisis del Sistema:** Definición del modelo de dominio y diccionario de datos (`Doc 2.1`) junto con la matriz de transición de estados (`Doc 2.2`).

* **Etapa 3 — Diseño e Implementación:** Arquitectura de 3 capas, diseño de interfaz de grilla horaria y Diagrama Entidad-Relación (`Doc 3.1`), más la lógica de negocio en pseudocódigo estructurado (`Doc 3.2`) y su implementación funcional en Java.

##  Requerimientos y Casos de Uso

El código fuente implementa el **100 % de los requerimientos funcionales** y procesos definidos en la documentación técnica:

| Código | Requerimiento / Proceso | Descripción Funcional en el Código | 
| ----- | ----- | ----- | 
| **RF-01** | Validación de disponibilidad | Impide registrar dos reservas activas en la misma cancha, fecha y franja horaria (`14:00` a `00:00` hs). | 
| **RF-02** | Gestión de clientes | Registro centralizado con validación de teléfono para notificaciones e identificación rápida de clientes recurrentes por DNI o ID. | 
| **RF-03** | Cobro y validación de seña | Exige un pago mínimo equivalente al $50\%$ del valor de la cancha para confirmar el turno. | 
| **RF-04** | Reporte diario de caja y agenda | Lista todos los ingresos registrados en caja y los turnos ocupados ordenados por horario para una fecha dada. | 
| **CU-01** | Registrar Reserva de Cancha | Verifica disponibilidad, calcula la seña mínima ($50\%$), determina el estado inicial (`PENDIENTE` o `CONFIRMADA`) y registra ingresos en caja. | 
| **CU-02** | Procesar Cobro de Seña | Permite buscar reservas pendientes por DNI del cliente o ID de reserva, validar el monto acumulado y confirmar el turno. | 
| **CU-03** | Cancelar / Liberar Turno | Libera la cancha en la grilla y evalúa si corresponde retención de seña por cancelación tardía ($< 24\text{ horas}$). | 
| **Complementario** | Expiración automática | Cancela de oficio las reservas en estado `PENDIENTE` que superan las $2\text{ horas}$ sin abonar la seña mínima. | 
| **Complementario** | Finalización de turno | Registra la liquidación del saldo restante cuando el cliente asiste y pasa la reserva a estado `FINALIZADA`. | 

##  Arquitectura del Software

Siguiendo el **Documento 3.1**, la aplicación (`FutbolPoint.java`) está organizada bajo una **arquitectura de 3 capas** desacopladas más el modelo de dominio, encapsuladas en clases estáticas dentro de un único archivo autocontenido para facilitar su portabilidad y ejecución:

1. **Modelo de Dominio (`Cliente`, `Cancha`, `Reserva`, `MovimientoCaja`, `EstadoReserva`):**

   * Representa las entidades centrales del negocio, sus atributos, claves identificatorias y el enumerado de estados válidos de una reserva.

2. **Capa de Persistencia (`PersistenciaFutbolPoint`):**

   * Gestiona el almacenamiento estructurado en memoria mediante colecciones (`ArrayList`) y secuencias autoincrementales (`idCliente`, `idCancha`, `idReserva`, `idMovimiento`), emulando las operaciones CRUD de la base de datos relacional del DER.

3. **Capa de Lógica de Negocio (`ServicioFutbolPoint`):**

   * Contiene todas las reglas, cálculos financieros y validaciones del sistema (`RegistrarCliente`, `RegistrarReserva`, `ProcesarCobroSeña`, `FinalizarTurnoYLiquidarSaldo`, `CancelarLiberarTurno`, `VerificarExpiracionReservas` y consultas de reportes).

4. **Capa de Presentación (`InterfazFutbolPoint`):**

   * Implementa la interfaz de usuario por consola con el **Panel Superior** (selector de fecha y filtro por tipo de cancha: `Fútbol 5`, `Fútbol 7` o `TODAS`), la **Matriz Central** (grilla horaria de `14:00` a `00:00` hs codificada por colores) y el **Panel Lateral** (formulario de alta con cálculo automático de seña).

##  Modelo de Datos y Ciclo de Vida de una Reserva

### Diagrama Entidad-Relación (DER)

```
erDiagram
    CLIENTE ||--o{ RESERVA : realiza
    CANCHA ||--o{ RESERVA : tiene
    RESERVA ||--o{ MOVIMIENTO_CAJA : genera

    CLIENTE {
        int idCliente PK
        string dni
        string nombre
        string telefono
        string email
    }

    CANCHA {
        int idCancha PK
        string nombre
        string tipoSintetico
        int capacidadJugadores
        double precioHora
    }

    RESERVA {
        int idReserva PK
        int idCliente FK
        int idCancha FK
        date fecha
        time horaInicio
        string estado
        double montoTotal
        double montoSena
        datetime fechaHoraCreacion
    }

    MOVIMIENTO_CAJA {
        int idMovimiento PK
        int idReserva FK
        date fechaMovimiento
        double monto
        string medioPago
    }

```

### Diagrama de Transición de Estados (`Doc 2.2`)

```
stateDiagram-v2
    [*] --> PENDIENTE : Crear Reserva (Seña < 50%)
    [*] --> CONFIRMADA : Crear Reserva (Seña >= 50%)
    PENDIENTE --> CONFIRMADA : Registrar Pago (Acumulado >= 50%)
    PENDIENTE --> CANCELADA : Expiración (2 hs) o Solicitud Usuario
    CONFIRMADA --> CANCELADA : Cancelar Turno (Penalización si < 24 hs)
    CONFIRMADA --> FINALIZADA : Cliente Asiste y Liquida Saldo
    CANCELADA --> [*]
    FINALIZADA --> [*]

```

##  Reglas de Negocio Implementadas

* **Grilla Horaria y Codificación Visual:** Los turnos tienen una duración de $1\text{ hora}$ y se distribuyen entre las `14:00` y las `00:00` hs (último turno inicia a las `23:00` hs). Cada franja se visualiza con su estado:

  * `[VERDE - Libre]`: Horario disponible para reservar.

  * `[AMARILLO - Pendiente de Seña]`: Turno bloqueado temporalmente a la espera de completar el $50\%$ de seña.

  * `[ROJO - Confirmado]`: Turno asegurado con seña abonada ($\ge 50\%$).

  * `[AZUL - Finalizada]`: Turno jugado y abonado en su totalidad ($100\%$).

* **Cálculo Automático de Seña (**$\ge 50\%$**):** Al seleccionar una cancha, el sistema calcula automáticamente `precioHora * 0.50`. Si el cliente abona ese monto o más al reservar, el estado pasa directo a `CONFIRMADA`; si abona menos (o `$0`), queda en `PENDIENTE`.

* **Plazo de Tolerancia de 2 Horas:** El proceso `VerificarExpiracionReservas` evalúa la diferencia en minutos entre `fechaHoraCreacion` y la hora actual. Si transcurrieron $120\text{ minutos}$ o más y la reserva sigue `PENDIENTE`, se cancela automáticamente y libera la cancha.

* **Política de Cancelación (Regla de 24 Horas):** Al ejecutar `CancelarLiberarTurno`, se calcula la diferencia en horas hasta el inicio del partido:

  * Si la anticipación es menor a $24\text{ horas}$ y existe seña abonada, el sistema informa la **retención de la seña** en concepto de penalización.

  * Si la anticipación es de $24\text{ horas}$ o más, informa que corresponde el **reintegro de la seña**.

##  Instalación, Compilación y Ejecución

### Requisitos Previos

* **Java Development Kit (JDK):** Versión `17` o superior (compatible desde Java 8 en adelante gracias al uso estándar de `java.time`).

* Terminal o consola de comandos (o cualquier IDE como IntelliJ IDEA, Eclipse o VS Code).

### Pasos para Ejecutar desde Terminal

1. **Clonar el repositorio:**

   ```
   git clone https://github.com/Renzolix/Proyecto-FutbolPoint.git/src
   
   ```

2. **Compilar el código fuente:**

   ```
   javac -encoding UTF-8 FutbolPoint.java
   
   ```

3. **Ejecutar el programa:**

   ```
   java FutbolPoint
   
   ```

### Modos de Ejecución Disponibles

* **Modo Demostración Integral (Activado por defecto en `main`):**
  Al ejecutar el programa, se precargan 3 canchas (dos de `Fútbol 5` y una de `Fútbol 7`) y se ejecuta de forma automática una secuencia de prueba que valida los 4 requerimientos funcionales, los 3 casos de uso, la visualización de la grilla horaria, la expiración automática a las 2 horas y el reporte diario de caja.

* **Modo Menú Interactivo por Consola:**
  Para operar el sistema manualmente como administrador o encargado de caja, simplemente descomenta la última línea dentro del método `main` en `FutbolPoint.java`:

  ```
  // Descomenta la siguiente línea si deseas operar el menú interactivo por consola:
  ui.iniciarMenuInteractivo();
  
  ```

  Luego vuelve a compilar y ejecutar para navegar por las 8 opciones interactivas del sistema.

##  Autores

Proyecto desarrollado por los integrantes de la **Comisión A — Taller de Tecnología**:

* **Gonzalez**

* **Aricoma**

* **Jaime**

* **Rinaldoni**