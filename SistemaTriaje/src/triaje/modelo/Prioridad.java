package triaje.modelo;

/** Niveles didácticos; la aplicación no decide una clasificación clínica. */
public enum Prioridad {
    NIVEL_1(1, "Muy alta"), NIVEL_2(2, "Alta"), NIVEL_3(3, "Media"),
    NIVEL_4(4, "Baja"), NIVEL_5(5, "Muy baja");

    private final int nivel;
    private final String descripcion;

    Prioridad(int nivel, String descripcion) {
        this.nivel = nivel;
        this.descripcion = descripcion;
    }

    public int getNivel() { return nivel; }

    @Override
    public String toString() { return nivel + " - " + descripcion; }
}
