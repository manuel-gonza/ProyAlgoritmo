package triaje.modelo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Datos inmutables: una prioridad no puede cambiar sin reordenar la cola.
 */
public final class Paciente implements Comparable<Paciente> {

    private final int turno;
    private final String dni;
    private final String nombre;
    private final int edad;
    private final String motivo;
    private final Prioridad prioridad;
    private final LocalTime llegada;

    public Paciente(int turno, String dni, String nombre, int edad, String motivo, Prioridad prioridad) {
        if (turno < 1) {
            throw new IllegalArgumentException("Turno inválido.");
        }
//validar dni
        if (dni == null) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos.");
        }

        if (!dni.trim().matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos.");
        }
// Validar nombre
        if (nombre == null) {
            throw new IllegalArgumentException("Ingrese un nombre de 1 a 80 caracteres.");
        }

        if (nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un nombre de 1 a 80 caracteres.");
        }

        if (nombre.trim().length() > 80) {
            throw new IllegalArgumentException("Ingrese un nombre de 1 a 80 caracteres.");
        }

// Validar edad
        if (edad < 0) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 120 años.");
        }

        if (edad > 120) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 120 años.");
        }

// Validar motivo
        if (motivo == null) {
            throw new IllegalArgumentException("Ingrese un motivo de 1 a 160 caracteres.");
        }

        if (motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un motivo de 1 a 160 caracteres.");
        }

        if (motivo.trim().length() > 160) {
            throw new IllegalArgumentException("Ingrese un motivo de 1 a 160 caracteres.");
        }
        this.turno = turno;
        this.dni = dni.trim();
        this.nombre = nombre.trim();
        this.edad = edad;
        this.motivo = motivo.trim();
        this.prioridad = Objects.requireNonNull(prioridad, "Seleccione una prioridad.");
        this.llegada = LocalTime.now();
    }

    public int getTurno() {
        return turno;
    }

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    public int getEdad() {
        return edad;
    }

    public String getMotivo() {
        return motivo;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public String getHoraLlegada() {
        return llegada.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    /**
     * Menor nivel primero; el turno conserva FIFO incluso después de deshacer.
     */
    @Override
    public int compareTo(Paciente otro) {
        int diferencia = Integer.compare(prioridad.getNivel(), otro.prioridad.getNivel());
        return diferencia != 0 ? diferencia : Integer.compare(turno, otro.turno);
    }

    @Override
    public String toString() {
        return "Turno: " + turno + "\nDNI: " + dni + "\nNombre: " + nombre
                + "\nEdad: " + edad + "\nPrioridad: " + prioridad
                + "\nMotivo: " + motivo + "\nLlegada: " + getHoraLlegada();
    }
}
