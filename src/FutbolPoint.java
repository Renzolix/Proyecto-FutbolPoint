import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * SISTEMA FUTBOLPOINT - IMPLEMENTACIÓN INTEGRAL EN 3 CAPAS (Doc 3.1 y Doc 3.2)
 * Metodología: Modelo en Cascada (Waterfall)
 */
public class FutbolPoint {

    // =========================================================================
    // CAPA 1: MODELO DE DOMINIO Y ENTIDADES (Documento 2.1 - DER)
    // =========================================================================

    public enum EstadoReserva {
        PENDIENTE,
        CONFIRMADA,
        CANCELADA,
        FINALIZADA
    }

    public static class Cliente {
        private int idCliente;
        private String dni; // Incorporado para soportar búsqueda por DNI de CU-02
        private String nombre;
        private String telefono;
        private String email;

        public Cliente(int idCliente, String dni, String nombre, String telefono, String email) {
            this.idCliente = idCliente;
            this.dni = dni;
            this.nombre = nombre;
            this.telefono = telefono;
            this.email = email;
        }

        public int getIdCliente() { return idCliente; }
        public String getDni() { return dni; }
        public String getNombre() { return nombre; }
        public String getTelefono() { return telefono; }
        public String getEmail() { return email; }

        @Override
        public String toString() {
            return String.format("ID: %d | DNI: %s | %s | Tel: %s | Email: %s",
                    idCliente, dni, nombre, telefono, email);
        }
    }

    public static class Cancha {
        private int idCancha;
        private String nombre;
        private String tipoSintetico; // "Fútbol 5" o "Fútbol 7"
        private int capacidadJugadores;
        private double precioHora;

        public Cancha(int idCancha, String nombre, String tipoSintetico, int capacidadJugadores, double precioHora) {
            this.idCancha = idCancha;
            this.nombre = nombre;
            this.tipoSintetico = tipoSintetico;
            this.capacidadJugadores = capacidadJugadores;
            this.precioHora = precioHora;
        }

        public int getIdCancha() { return idCancha; }
        public String getNombre() { return nombre; }
        public String getTipoSintetico() { return tipoSintetico; }
        public int getCapacidadJugadores() { return capacidadJugadores; }
        public double getPrecioHora() { return precioHora; }
        public double calcularSeñaRequerida() { return precioHora * 0.50; }

        @Override
        public String toString() {
            return String.format("ID: %d | %s (%s - %d jug.) | Tarifa: $%.2f/h | Seña 50%%: $%.2f",
                    idCancha, nombre, tipoSintetico, capacidadJugadores, precioHora, calcularSeñaRequerida());
        }
    }

    public static class Reserva {
        private int idReserva;
        private LocalDate fecha;
        private LocalTime horaInicio;
        private int idCliente;
        private int idCancha;
        private EstadoReserva estado;
        private double montoTotal;
        private double montoSeña;
        private LocalDateTime fechaHoraCreacion;

        public Reserva(int idReserva, LocalDate fecha, LocalTime horaInicio, int idCliente, int idCancha,
                       EstadoReserva estado, double montoTotal, double montoSeña, LocalDateTime fechaHoraCreacion) {
            this.idReserva = idReserva;
            this.fecha = fecha;
            this.horaInicio = horaInicio;
            this.idCliente = idCliente;
            this.idCancha = idCancha;
            this.estado = estado;
            this.montoTotal = montoTotal;
            this.montoSeña = montoSeña;
            this.fechaHoraCreacion = fechaHoraCreacion;
        }

        public int getIdReserva() { return idReserva; }
        public LocalDate getFecha() { return fecha; }
        public LocalTime getHoraInicio() { return horaInicio; }
        public int getIdCliente() { return idCliente; }
        public int getIdCancha() { return idCancha; }
        public EstadoReserva getEstado() { return estado; }
        public void setEstado(EstadoReserva estado) { this.estado = estado; }
        public double getMontoTotal() { return montoTotal; }
        public double getMontoSeña() { return montoSeña; }
        public void setMontoSeña(double montoSeña) { this.montoSeña = montoSeña; }
        public LocalDateTime getFechaHoraCreacion() { return fechaHoraCreacion; }
        public double getSaldoPendiente() { return montoTotal - montoSeña; }
    }

    public static class MovimientoCaja {
        private int idMovimiento;
        private int idReserva;
        private LocalDate fechaMovimiento;
        private double monto;
        private String medioPago;

        public MovimientoCaja(int idMovimiento, int idReserva, LocalDate fechaMovimiento, double monto, String medioPago) {
            this.idMovimiento = idMovimiento;
            this.idReserva = idReserva;
            this.fechaMovimiento = fechaMovimiento;
            this.monto = monto;
            this.medioPago = medioPago;
        }

        public int getIdMovimiento() { return idMovimiento; }
        public int getIdReserva() { return idReserva; }
        public LocalDate getFechaMovimiento() { return fechaMovimiento; }
        public double getMonto() { return monto; }
        public String getMedioPago() { return medioPago; }
    }

    // =========================================================================
    // CAPA 2: PERSISTENCIA / BASE DE DATOS EN MEMORIA (Documento 3.1)
    // =========================================================================

    public static class PersistenciaFutbolPoint {
        private final List<Cliente> clientes = new ArrayList<>();
        private final List<Cancha> canchas = new ArrayList<>();
        private final List<Reserva> reservas = new ArrayList<>();
        private final List<MovimientoCaja> movimientosCaja = new ArrayList<>();

        private int secuenciaCliente = 1;
        private int secuenciaCancha = 1;
        private int secuenciaReserva = 1;
        private int secuenciaMovimiento = 1;

        public Cliente guardarCliente(String dni, String nombre, String telefono, String email) {
            Cliente nuevo = new Cliente(secuenciaCliente++, dni, nombre, telefono, email);
            clientes.add(nuevo);
            return nuevo;
        }

        public Cliente obtenerClientePorId(int idCliente) {
            for (Cliente c : clientes) {
                if (c.getIdCliente() == idCliente) return c;
            }
            return null;
        }

        public Cliente buscarClientePorDni(String dni) {
            for (Cliente c : clientes) {
                if (c.getDni().equalsIgnoreCase(dni.trim())) return c;
            }
            return null;
        }

        public List<Cliente> listarClientes() {
            return new ArrayList<>(clientes);
        }

        public Cancha guardarCancha(String nombre, String tipoSintetico, int capacidadJugadores, double precioHora) {
            Cancha nueva = new Cancha(secuenciaCancha++, nombre, tipoSintetico, capacidadJugadores, precioHora);
            canchas.add(nueva);
            return nueva;
        }

        public Cancha obtenerCanchaPorId(int idCancha) {
            for (Cancha c : canchas) {
                if (c.getIdCancha() == idCancha) return c;
            }
            return null;
        }

        public List<Cancha> obtenerCanchasPorTipo(String filtroTipo) {
            List<Cancha> resultado = new ArrayList<>();
            for (Cancha c : canchas) {
                if (filtroTipo == null || filtroTipo.equalsIgnoreCase("TODAS")
                        || c.getTipoSintetico().equalsIgnoreCase(filtroTipo.trim())) {
                    resultado.add(c);
                }
            }
            return resultado;
        }

        public int guardarReserva(int idCliente, int idCancha, LocalDate fecha, LocalTime hora,
                                  double precioCancha, double montoSeña, EstadoReserva estadoInicial) {
            int idGenerado = secuenciaReserva++;
            Reserva nueva = new Reserva(idGenerado, fecha, hora, idCliente, idCancha,
                    estadoInicial, precioCancha, montoSeña, LocalDateTime.now());
            reservas.add(nueva);
            return idGenerado;
        }

        public Reserva obtenerReserva(int idReserva) {
            for (Reserva r : reservas) {
                if (r.getIdReserva() == idReserva) return r;
            }
            return null;
        }

        public List<Reserva> listarReservas() {
            return new ArrayList<>(reservas);
        }

        public void registrarMovimientoCaja(int idReserva, LocalDate fecha, double monto, String medioPago) {
            movimientosCaja.add(new MovimientoCaja(secuenciaMovimiento++, idReserva, fecha, monto, medioPago));
        }

        public List<MovimientoCaja> obtenerMovimientosCajaPorFecha(LocalDate fecha) {
            List<MovimientoCaja> delDia = new ArrayList<>();
            for (MovimientoCaja m : movimientosCaja) {
                if (m.getFechaMovimiento().equals(fecha)) {
                    delDia.add(m);
                }
            }
            return delDia;
        }
    }

    // =========================================================================
    // CAPA 3: LÓGICA DE NEGOCIO - SERVICIOS Y VALIDACIONES (Doc 3.1 y Doc 3.2)
    // =========================================================================

    public static class ServicioFutbolPoint {
        private final PersistenciaFutbolPoint db;

        public ServicioFutbolPoint(PersistenciaFutbolPoint db) {
            this.db = db;
        }

        // --- MÓDULO 1: GESTIÓN CENTRALIZADA DE CLIENTES (RF-02 | Doc 2.1) ---

        public boolean EsTelefonoValido(String telefono) {
            if (telefono == null) return false;
            String soloDigitos = telefono.replaceAll("[^0-9]", "");
            return soloDigitos.length() >= 7 && soloDigitos.length() <= 15;
        }

        public Cliente RegistrarCliente(String dni, String nombre, String telefono, String email) {
            if (dni == null || dni.trim().isEmpty() || nombre == null || nombre.trim().isEmpty()) {
                System.out.println("ERROR: DNI y nombre completo son obligatorios.");
                return null;
            }
            if (!EsTelefonoValido(telefono)) {
                System.out.println("ERROR: Debe ingresar un número de teléfono válido para notificaciones (7 a 15 dígitos).");
                return null;
            }
            Cliente clienteExistente = db.buscarClientePorDni(dni);
            if (clienteExistente != null) {
                System.out.println("Aviso: Cliente recurrente identificado -> " + clienteExistente);
                return clienteExistente;
            }
            Cliente nuevo = db.guardarCliente(dni.trim(), nombre.trim(), telefono.trim(), email == null ? "" : email.trim());
            System.out.println("Cliente registrado con éxito. ID: " + nuevo.getIdCliente());
            return nuevo;
        }

        public Cliente BuscarClientePorIdODni(String criterio) {
            if (criterio == null || criterio.trim().isEmpty()) return null;
            Cliente porDni = db.buscarClientePorDni(criterio);
            if (porDni != null) return porDni;
            try {
                int id = Integer.parseInt(criterio.trim());
                return db.obtenerClientePorId(id);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        // --- MÓDULO 2: CU-01 REGISTRAR RESERVA DE CANCHA (RF-01, RF-03 | Doc 3.2) ---

        public boolean EsHorarioValidoGrilla(LocalTime hora) {
            // Grilla horaria de 14:00 a 00:00 hs (turnos de 1 hora iniciando entre 14:00 y 23:00 inclusive)
            return hora != null && hora.getMinute() == 0 && hora.getHour() >= 14 && hora.getHour() <= 23;
        }

        public boolean VerificarDisponibilidad(int idCancha, LocalDate fecha, LocalTime hora) {
            for (Reserva r : db.listarReservas()) {
                if (r.getIdCancha() == idCancha
                        && r.getFecha().equals(fecha)
                        && r.getHoraInicio().equals(hora)
                        && r.getEstado() != EstadoReserva.CANCELADA) {
                    return false;
                }
            }
            return true;
        }

        public double ObtenerPrecioCancha(int idCancha) {
            Cancha c = db.obtenerCanchaPorId(idCancha);
            return c != null ? c.getPrecioHora() : 0.0;
        }

        public boolean RegistrarReserva(int idCliente, int idCancha, LocalDate fecha, LocalTime hora, double montoSeña) {
            // Validar existencia de cliente y franja horaria de grilla
            if (db.obtenerClientePorId(idCliente) == null) {
                System.out.println("ERROR: El cliente indicado no existe.");
                return false;
            }
            if (!EsHorarioValidoGrilla(hora)) {
                System.out.println("ERROR: El horario debe estar dentro de la grilla de 14:00 a 00:00 hs (en punto).");
                return false;
            }

            // 1. Validar disponibilidad de la cancha
            boolean disponible = VerificarDisponibilidad(idCancha, fecha, hora);
            if (!disponible) {
                System.out.println("ERROR: La cancha elegida se encuentra ocupada en ese horario.");
                return false;
            }

            // 2. Obtener tarifa y calcular seña mínima (50%)
            double precioCancha = ObtenerPrecioCancha(idCancha);
            if (precioCancha <= 0) {
                System.out.println("ERROR: La cancha seleccionada no existe.");
                return false;
            }
            if (montoSeña < 0 || montoSeña > precioCancha) {
                System.out.println("ERROR: El monto de la seña no puede ser negativo ni superar el total ($" + precioCancha + ").");
                return false;
            }
            double señaMinima = precioCancha * 0.50;

            // 3. Determinar el estado inicial según el pago realizado
            EstadoReserva estadoInicial;
            if (montoSeña >= señaMinima) {
                estadoInicial = EstadoReserva.CONFIRMADA;
            } else {
                // Queda registrada como Pendiente por 2 horas para recibir el pago
                estadoInicial = EstadoReserva.PENDIENTE;
                System.out.printf("Aviso: Reserva registrada como PENDIENTE. Dispone de 2 hs para abonar la seña mínima de $%.2f%n", señaMinima);
            }

            // 4. Crear registro en la base de datos
            int idReserva = db.guardarReserva(idCliente, idCancha, fecha, hora, precioCancha, montoSeña, estadoInicial);

            // Si abonó seña al momento de reservar, registrar ingreso en caja
            if (montoSeña > 0) {
                db.registrarMovimientoCaja(idReserva, LocalDate.now(), montoSeña, "Seña Inicial");
            }

            System.out.println("Reserva registrada con éxito. ID: " + idReserva + " | Estado: " + estadoInicial);
            return true;
        }

        // --- MÓDULO 3: CU-02 PROCESAR COBRO DE SEÑA (RF-03 | Doc 1.2, 2.2, 3.2) ---

        public List<Reserva> BuscarReservasPendientesPorDniOId(String criterio) {
            List<Reserva> encontradas = new ArrayList<>();
            if (criterio == null || criterio.trim().isEmpty()) return encontradas;

            Cliente clientePorDni = db.buscarClientePorDni(criterio.trim());
            int idNumerico = -1;
            try {
                idNumerico = Integer.parseInt(criterio.trim());
            } catch (NumberFormatException ignored) {}

            for (Reserva r : db.listarReservas()) {
                if (r.getEstado() == EstadoReserva.PENDIENTE) {
                    boolean coincideReserva = (idNumerico != -1 && r.getIdReserva() == idNumerico);
                    boolean coincideClienteDni = (clientePorDni != null && r.getIdCliente() == clientePorDni.getIdCliente());
                    if (coincideReserva || coincideClienteDni) {
                        encontradas.add(r);
                    }
                }
            }
            return encontradas;
        }

        public boolean ProcesarCobroSeña(int idReserva, double montoAbonado, String medioPago) {
            // 1. Buscar la reserva en la base de datos
            Reserva reserva = db.obtenerReserva(idReserva);
            if (reserva == null) {
                System.out.println("ERROR: No se encontró una reserva con ese ID.");
                return false;
            }
            if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
                System.out.println("ERROR: La reserva no está pendiente de seña (Estado actual: " + reserva.getEstado() + ").");
                return false;
            }
            if (montoAbonado <= 0) {
                System.out.println("ERROR: El monto abonado debe ser mayor a cero.");
                return false;
            }

            // 2. Validar que el pago cubra el 50% exigido
            double señaMinima = reserva.getMontoTotal() * 0.50;
            double montoAcumulado = reserva.getMontoSeña() + montoAbonado;
            if (montoAcumulado > reserva.getMontoTotal()) {
                System.out.printf("ERROR: El monto acumulado ($%.2f) supera el valor total del turno ($%.2f).%n",
                        montoAcumulado, reserva.getMontoTotal());
                return false;
            }

            if (montoAcumulado >= señaMinima) {
                // Actualizar estado a CONFIRMADA y registrar el ingreso en caja
                reserva.setEstado(EstadoReserva.CONFIRMADA);
                reserva.setMontoSeña(montoAcumulado);
                db.registrarMovimientoCaja(idReserva, LocalDate.now(), montoAbonado, medioPago);
                System.out.println("Pago registrado con éxito. La reserva ID " + idReserva + " ahora está CONFIRMADA.");
                return true;
            } else {
                System.out.printf("ERROR: El monto abonado no alcanza el 50%% mínimo requerido ($%.2f).%n", señaMinima);
                return false;
            }
        }

        // --- MÓDULO 4: FINALIZACIÓN DE TURNO Y LIQUIDACIÓN DE SALDO (Doc 2.1, 2.2) ---

        public boolean FinalizarTurnoYLiquidarSaldo(int idReserva, double montoSaldoAbonado, String medioPago) {
            Reserva reserva = db.obtenerReserva(idReserva);
            if (reserva == null) {
                System.out.println("ERROR: No se encontró una reserva con ese ID.");
                return false;
            }
            if (reserva.getEstado() != EstadoReserva.CONFIRMADA) {
                System.out.println("ERROR: Solo se pueden finalizar reservas en estado CONFIRMADA (Estado actual: " + reserva.getEstado() + ").");
                return false;
            }

            double saldoPendiente = reserva.getSaldoPendiente();
            if (montoSaldoAbonado < saldoPendiente) {
                System.out.printf("ERROR: El monto abonado ($%.2f) no cubre el saldo pendiente ($%.2f).%n",
                        montoSaldoAbonado, saldoPendiente);
                return false;
            }

            if (saldoPendiente > 0) {
                db.registrarMovimientoCaja(idReserva, LocalDate.now(), saldoPendiente, medioPago + " (Saldo Final)");
            }
            reserva.setMontoSeña(reserva.getMontoTotal());
            reserva.setEstado(EstadoReserva.FINALIZADA);
            System.out.printf("Turno finalizado con éxito. Saldo de $%.2f liquidado. Reserva ID %d -> FINALIZADA.%n",
                    saldoPendiente, idReserva);
            return true;
        }

        // --- MÓDULO 5: CU-03 CANCELAR / LIBERAR TURNO (Doc 1.2, 2.2, 3.2) ---

        public long CalcularDiferenciaHoras(LocalDateTime fechaHoraActual, LocalDate fecha, LocalTime horaInicio) {
            LocalDateTime fechaHoraTurno = LocalDateTime.of(fecha, horaInicio);
            return ChronoUnit.HOURS.between(fechaHoraActual, fechaHoraTurno);
        }

        public boolean CancelarLiberarTurno(int idReserva, LocalDateTime fechaHoraActual) {
            // 1. Buscar la reserva activa
            Reserva reserva = db.obtenerReserva(idReserva);
            if (reserva == null || reserva.getEstado() == EstadoReserva.CANCELADA
                    || reserva.getEstado() == EstadoReserva.FINALIZADA) {
                System.out.println("ERROR: La reserva no existe o ya no puede ser cancelada.");
                return false;
            }

            // 2. Verificar regla de anticipación de 24 horas (CU-03)
            long horasAnticipacion = CalcularDiferenciaHoras(fechaHoraActual, reserva.getFecha(), reserva.getHoraInicio());
            if (horasAnticipacion < 24 && reserva.getMontoSeña() > 0) {
                // Se aplica penalización: el complejo retiene la seña
                System.out.printf("Aviso: Cancelación con menos de 24 hs. Se aplica penalización (retención de seña de $%.2f).%n",
                        reserva.getMontoSeña());
            } else {
                if (reserva.getMontoSeña() > 0) {
                    System.out.printf("Aviso: Cancelación en término. Corresponde reintegro de seña de $%.2f%n",
                            reserva.getMontoSeña());
                }
            }

            // 3. Actualizar estado a CANCELADA y liberar el horario en la grilla
            reserva.setEstado(EstadoReserva.CANCELADA);
            System.out.println("Turno cancelado con éxito. La cancha vuelve a estar disponible en la grilla.");
            return true;
        }

        // --- MÓDULO 6: EXPIRACIÓN AUTOMÁTICA DE RESERVAS PENDIENTES (2 HS) (Doc 2.2, 3.2) ---

        public void VerificarExpiracionReservas(LocalDateTime fechaHoraActual) {
            for (Reserva reserva : db.listarReservas()) {
                if (reserva.getEstado() == EstadoReserva.PENDIENTE
                        && ChronoUnit.MINUTES.between(reserva.getFechaHoraCreacion(), fechaHoraActual) >= 120) {
                    reserva.setEstado(EstadoReserva.CANCELADA);
                    System.out.println("Sistema: Reserva ID " + reserva.getIdReserva()
                            + " cancelada automáticamente por vencimiento de plazo (2 hs).");
                }
            }
        }

        // --- MÓDULO 7: CONSULTAS PARA GRILLA HORARIA Y REPORTES (RF-04 | Doc 3.1) ---

        public Reserva ObtenerReservaActivaEnSlot(int idCancha, LocalDate fecha, LocalTime hora) {
            for (Reserva r : db.listarReservas()) {
                if (r.getIdCancha() == idCancha
                        && r.getFecha().equals(fecha)
                        && r.getHoraInicio().equals(hora)
                        && r.getEstado() != EstadoReserva.CANCELADA) {
                    return r;
                }
            }
            return null;
        }

        public List<Cancha> ObtenerCanchasFiltradas(String filtroTipo) {
            return db.obtenerCanchasPorTipo(filtroTipo);
        }

        public List<MovimientoCaja> ObtenerMovimientosDiarios(LocalDate fecha) {
            return db.obtenerMovimientosCajaPorFecha(fecha);
        }

        public List<Reserva> ObtenerAgendaOcupadaPorFecha(LocalDate fecha) {
            List<Reserva> ocupados = new ArrayList<>();
            for (Reserva r : db.listarReservas()) {
                if (r.getFecha().equals(fecha) && r.getEstado() != EstadoReserva.CANCELADA) {
                    ocupados.add(r);
                }
            }
            ocupados.sort(Comparator.comparing(Reserva::getHoraInicio).thenComparingInt(Reserva::getIdCancha));
            return ocupados;
        }
    }

    // =========================================================================
    // CAPA 4: PRESENTACIÓN / INTERFAZ DE USUARIO (Documento 3.1)
    // =========================================================================

    public static class InterfazFutbolPoint {
        private final PersistenciaFutbolPoint db;
        private final ServicioFutbolPoint servicio;
        private final Scanner scanner;

        public InterfazFutbolPoint(PersistenciaFutbolPoint db, ServicioFutbolPoint servicio) {
            this.db = db;
            this.servicio = servicio;
            this.scanner = new Scanner(System.in);
        }

        public void mostrarGrillaHoraria(LocalDate fechaSeleccionada, String filtroTipoCancha) {
            System.out.println("\n==========================================================================");
            System.out.println("  PANTALLA PRINCIPAL DE RESERVAS - FUTBOLPOINT (Doc 3.1)");
            System.out.printf("  PANEL SUPERIOR -> Fecha: %s | Filtro Tipo Cancha: %s%n",
                    fechaSeleccionada, filtroTipoCancha.toUpperCase());
            System.out.println("==========================================================================");

            List<Cancha> canchas = servicio.ObtenerCanchasFiltradas(filtroTipoCancha);
            if (canchas.isEmpty()) {
                System.out.println("No hay canchas registradas para el filtro seleccionado.");
                return;
            }

            for (Cancha c : canchas) {
                System.out.printf("%n>> %s [%s | Cap: %d jug.] - Tarifa: $%.2f | Seña mínima (50%%): $%.2f%n",
                        c.getNombre(), c.getTipoSintetico(), c.getCapacidadJugadores(),
                        c.getPrecioHora(), c.calcularSeñaRequerida());
                System.out.println("--------------------------------------------------------------------------");

                // Grilla horaria de 14:00 a 00:00 hs
                for (int h = 14; h <= 23; h++) {
                    LocalTime inicio = LocalTime.of(h, 0);
                    LocalTime fin = (h == 23) ? LocalTime.MIDNIGHT : LocalTime.of(h + 1, 0);
                    Reserva r = servicio.ObtenerReservaActivaEnSlot(c.getIdCancha(), fechaSeleccionada, inicio);

                    String estadoVisual;
                    if (r == null) {
                        estadoVisual = "[VERDE  - Libre]";
                    } else if (r.getEstado() == EstadoReserva.PENDIENTE) {
                        Cliente cli = db.obtenerClientePorId(r.getIdCliente());
                        estadoVisual = String.format("[AMARILLO - Pendiente de Seña] -> Reserva #%d (%s | Seña: $%.2f/$%.2f)",
                                r.getIdReserva(), cli != null ? cli.getNombre() : "N/A",
                                r.getMontoSeña(), r.getMontoTotal() * 0.50);
                    } else if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                        Cliente cli = db.obtenerClientePorId(r.getIdCliente());
                        estadoVisual = String.format("[ROJO   - Confirmado]        -> Reserva #%d (%s | Saldo: $%.2f)",
                                r.getIdReserva(), cli != null ? cli.getNombre() : "N/A", r.getSaldoPendiente());
                    } else {
                        Cliente cli = db.obtenerClientePorId(r.getIdCliente());
                        estadoVisual = String.format("[AZUL   - Finalizada]        -> Reserva #%d (%s)",
                                r.getIdReserva(), cli != null ? cli.getNombre() : "N/A");
                    }
                    System.out.printf("  %s - %s hs : %s%n", inicio, fin, estadoVisual);
                }
            }
            System.out.println("==========================================================================\n");
        }

        public void mostrarReporteDiario(LocalDate fechaReporte) {
            System.out.println("\n==========================================================================");
            System.out.println("  REPORTE DIARIO DE CAJA Y AGENDA (RF-04) - Fecha: " + fechaReporte);
            System.out.println("==========================================================================");

            // 1. Recaudación diaria
            List<MovimientoCaja> movimientos = servicio.ObtenerMovimientosDiarios(fechaReporte);
            double totalCaja = 0.0;
            System.out.println("--- MOVIMIENTOS DE CAJA ---");
            if (movimientos.isEmpty()) {
                System.out.println("  Sin ingresos registrados en la fecha.");
            } else {
                for (MovimientoCaja m : movimientos) {
                    totalCaja += m.getMonto();
                    System.out.printf("  Mov #%d | Reserva #%d | Monto: $%.2f | Medio: %s%n",
                            m.getIdMovimiento(), m.getIdReserva(), m.getMonto(), m.getMedioPago());
                }
            }
            System.out.printf("  >>> RECAUDACIÓN DIARIA TOTAL: $%.2f%n", totalCaja);

            // 2. Lista de turnos ocupados por fecha
            List<Reserva> agenda = servicio.ObtenerAgendaOcupadaPorFecha(fechaReporte);
            System.out.println("\n--- AGENDA DE TURNOS OCUPADOS ---");
            if (agenda.isEmpty()) {
                System.out.println("  No hay turnos ocupados para esta fecha.");
            } else {
                for (Reserva r : agenda) {
                    Cancha cancha = db.obtenerCanchaPorId(r.getIdCancha());
                    Cliente cliente = db.obtenerClientePorId(r.getIdCliente());
                    System.out.printf("  %s hs | %s (%s) | Cliente: %s (DNI: %s) | Estado: %s | Seña: $%.2f / Total: $%.2f%n",
                            r.getHoraInicio(),
                            cancha != null ? cancha.getNombre() : "ID " + r.getIdCancha(),
                            cancha != null ? cancha.getTipoSintetico() : "",
                            cliente != null ? cliente.getNombre() : "ID " + r.getIdCliente(),
                            cliente != null ? cliente.getDni() : "-",
                            r.getEstado(),
                            r.getMontoSeña(),
                            r.getMontoTotal());
                }
            }
            System.out.println("==========================================================================\n");
        }

        public void iniciarMenuInteractivo() {
            LocalDate fechaActualGrilla = LocalDate.now();
            String filtroActualCancha = "TODAS";
            boolean salir = false;

            while (!salir) {
                System.out.println("==================== MENÚ SISTEMA FUTBOLPOINT ====================");
                System.out.println("1. Ver Grilla Horaria 14:00 - 00:00 hs (Doc 3.1)");
                System.out.println("2. Registrar / Buscar Cliente (RF-02)");
                System.out.println("3. CU-01: Registrar Reserva de Cancha (con cálculo automático de seña 50%)");
                System.out.println("4. CU-02: Procesar Cobro de Seña (Búsqueda por DNI o ID)");
                System.out.println("5. Finalizar Turno y Liquidar Saldo Restante (Doc 2.2)");
                System.out.println("6. CU-03: Cancelar / Liberar Turno (Regla 24 hs)");
                System.out.println("7. Ejecutar Control Automático de Expiración (2 hs)");
                System.out.println("8. RF-04: Reporte Diario de Caja y Agenda");
                System.out.println("0. Salir");
                System.out.print("Seleccione una opción: ");

                String opcion = scanner.nextLine().trim();
                switch (opcion) {
                    case "1":
                        fechaActualGrilla = leerFecha("Ingrese fecha (AAAA-MM-DD) [Enter para " + fechaActualGrilla + "]: ", fechaActualGrilla);
                        System.out.print("Filtro tipo de cancha (Fútbol 5 / Fútbol 7 / TODAS) [Enter para " + filtroActualCancha + "]: ");
                        String filtro = scanner.nextLine().trim();
                        if (!filtro.isEmpty()) filtroActualCancha = filtro;
                        mostrarGrillaHoraria(fechaActualGrilla, filtroActualCancha);
                        break;

                    case "2":
                        System.out.print("Ingrese DNI del cliente: ");
                        String dni = scanner.nextLine();
                        System.out.print("Ingrese Nombre Completo: ");
                        String nombre = scanner.nextLine();
                        System.out.print("Ingrese Teléfono (ej. 2615551234): ");
                        String telefono = scanner.nextLine();
                        System.out.print("Ingrese Email: ");
                        String email = scanner.nextLine();
                        servicio.RegistrarCliente(dni, nombre, telefono, email);
                        break;

                    case "3":
                        System.out.println("\n--- PANEL LATERAL: NUEVA RESERVA ---");
                        System.out.print("Ingrese DNI o ID del cliente: ");
                        Cliente cli = servicio.BuscarClientePorIdODni(scanner.nextLine());
                        if (cli == null) {
                            System.out.println("Cliente no encontrado. Regístrelo primero en la opción 2.");
                            break;
                        }
                        System.out.println("Cliente seleccionado: " + cli);
                        for (Cancha c : db.obtenerCanchasPorTipo("TODAS")) {
                            System.out.println("  " + c);
                        }
                        int idCancha = leerEntero("Seleccione ID de Cancha: ");
                        Cancha canchaSel = db.obtenerCanchaPorId(idCancha);
                        if (canchaSel == null) {
                            System.out.println("ERROR: Cancha inválida.");
                            break;
                        }
                        // Cálculo automático de seña requerida (Panel Lateral Doc 3.1)
                        System.out.printf(">> Cálculo automático -> Total: $%.2f | Seña mínima requerida (50%%): $%.2f%n",
                                canchaSel.getPrecioHora(), canchaSel.calcularSeñaRequerida());

                        LocalDate fechaRes = leerFecha("Fecha del turno (AAAA-MM-DD): ", LocalDate.now());
                        int horaEntera = leerEntero("Hora de inicio (14 a 23): ");
                        double montoSeña = leerDouble("Monto de seña abonado en el acto ($0 si queda pendiente): ");
                        servicio.RegistrarReserva(cli.getIdCliente(), idCancha, fechaRes, LocalTime.of(horaEntera, 0), montoSeña);
                        break;

                    case "4":
                        System.out.print("Buscar reserva pendiente por DNI del cliente o ID de reserva: ");
                        String criterio = scanner.nextLine();
                        List<Reserva> pendientes = servicio.BuscarReservasPendientesPorDniOId(criterio);
                        if (pendientes.isEmpty()) {
                            System.out.println("No se encontraron reservas pendientes con ese criterio.");
                            break;
                        }
                        for (Reserva p : pendientes) {
                            System.out.printf("  Reserva #%d | Fecha: %s %s hs | Seña actual: $%.2f | Mínimo 50%%: $%.2f%n",
                                    p.getIdReserva(), p.getFecha(), p.getHoraInicio(), p.getMontoSeña(), p.getMontoTotal() * 0.50);
                        }
                        int idResCobro = leerEntero("Ingrese ID de reserva a cobrar: ");
                        double montoCobro = leerDouble("Ingrese monto percibido: ");
                        System.out.print("Medio de pago (Efectivo / Transferencia / Tarjeta): ");
                        String medio = scanner.nextLine();
                        servicio.ProcesarCobroSeña(idResCobro, montoCobro, medio);
                        break;

                    case "5":
                        int idResFin = leerEntero("Ingrese ID de reserva CONFIRMADA a finalizar: ");
                        Reserva rFin = db.obtenerReserva(idResFin);
                        if (rFin != null) {
                            System.out.printf("Saldo pendiente a liquidar: $%.2f%n", rFin.getSaldoPendiente());
                        }
                        double saldoAbonado = leerDouble("Ingrese monto del saldo recibido: ");
                        System.out.print("Medio de pago: ");
                        String medioSaldo = scanner.nextLine();
                        servicio.FinalizarTurnoYLiquidarSaldo(idResFin, saldoAbonado, medioSaldo);
                        break;

                    case "6":
                        int idResCan = leerEntero("Ingrese ID de reserva a cancelar: ");
                        servicio.CancelarLiberarTurno(idResCan, LocalDateTime.now());
                        break;

                    case "7":
                        int horasSimuladas = leerEntero("Horas transcurridas desde ahora para verificar vencimientos (ej. 0 o 3): ");
                        servicio.VerificarExpiracionReservas(LocalDateTime.now().plusHours(horasSimuladas));
                        break;

                    case "8":
                        LocalDate fechaRep = leerFecha("Ingrese fecha del reporte (AAAA-MM-DD) [Enter para hoy]: ", LocalDate.now());
                        mostrarReporteDiario(fechaRep);
                        break;

                    case "0":
                        salir = true;
                        System.out.println("Cerrando sistema FutbolPoint.");
                        break;

                    default:
                        System.out.println("Opción inválida.");
                }
            }
        }

        private LocalDate leerFecha(String mensaje, LocalDate porDefecto) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) return porDefecto;
            try {
                return LocalDate.parse(entrada);
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido, se mantiene " + porDefecto);
                return porDefecto;
            }
        }

        private int leerEntero(String mensaje) {
            while (true) {
                System.out.print(mensaje);
                try {
                    return Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Ingrese un número entero válido.");
                }
            }
        }

        private double leerDouble(String mensaje) {
            while (true) {
                System.out.print(mensaje);
                try {
                    return Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                } catch (NumberFormatException e) {
                    System.out.println("Ingrese un valor numérico válido.");
                }
            }
        }
    }

    // =========================================================================
    // PUNTO DE ENTRADA: PRECARGA, DEMOSTRACIÓN INTEGRAL Y MENÚ INTERACTIVO
    // =========================================================================

    public static void main(String[] args) {
        PersistenciaFutbolPoint db = new PersistenciaFutbolPoint();
        ServicioFutbolPoint servicio = new ServicioFutbolPoint(db);
        InterfazFutbolPoint ui = new InterfazFutbolPoint(db, servicio);

        // 1. Precarga inicial de Canchas (Fútbol 5 y Fútbol 7) y Clientes
        db.guardarCancha("Cancha 1 - Norte", "Fútbol 5", 10, 20000.0);
        db.guardarCancha("Cancha 2 - Sur", "Fútbol 5", 10, 20000.0);
        db.guardarCancha("Cancha 3 - Central", "Fútbol 7", 14, 28000.0);

        System.out.println("=== EJECUCIÓN DE PRUEBA INTEGRAL DEL DOCUMENTO FUTBOLPOINT ===\n");

        // RF-02: Registro de clientes con validación de teléfono
        Cliente c1 = servicio.RegistrarCliente("38123456", "Juan Pérez", "2615551234", "juan@email.com");
        Cliente c2 = servicio.RegistrarCliente("40987654", "María Gómez", "2614449876", "maria@email.com");

        LocalDate hoy = LocalDate.now();
        LocalDate pasadoMañana = hoy.plusDays(2);

        // CU-01: Reserva con seña parcial (< 50%) -> queda PENDIENTE (Amarillo)
        servicio.RegistrarReserva(c1.getIdCliente(), 1, hoy, LocalTime.of(18, 0), 4000.0);

        // CU-02: Búsqueda por DNI y cobro del resto de la seña -> pasa a CONFIRMADA (Rojo)
        List<Reserva> pendientesJuan = servicio.BuscarReservasPendientesPorDniOId("38123456");
        if (!pendientesJuan.isEmpty()) {
            servicio.ProcesarCobroSeña(pendientesJuan.get(0).getIdReserva(), 6000.0, "Transferencia");
        }

        // Doc 2.2: Cliente asiste y liquida saldo -> pasa a FINALIZADA
        servicio.FinalizarTurnoYLiquidarSaldo(1, 10000.0, "Efectivo");

        // CU-01 + CU-03: Reserva confirmada para pasado mañana y cancelación en término (> 24 hs -> reintegro)
        servicio.RegistrarReserva(c2.getIdCliente(), 3, pasadoMañana, LocalTime.of(20, 0), 14000.0);
        servicio.CancelarLiberarTurno(2, LocalDateTime.now());

        // Proceso Complementario: Reserva sin seña que queda PENDIENTE y expira a las 2 horas
        servicio.RegistrarReserva(c2.getIdCliente(), 2, hoy, LocalTime.of(21, 0), 0.0);

        // Doc 3.1: Visualización de Grilla Horaria (14:00 a 00:00 hs) antes de expiración
        ui.mostrarGrillaHoraria(hoy, "TODAS");

        // Simulación de vencimiento de plazo de 2 horas
        servicio.VerificarExpiracionReservas(LocalDateTime.now().plusHours(3));

        // RF-04: Reporte diario de caja y agenda
        ui.mostrarReporteDiario(hoy);

        // Descomenta la siguiente línea si deseas operar el menú interactivo por consola:
        // ui.iniciarMenuInteractivo();
    }
}