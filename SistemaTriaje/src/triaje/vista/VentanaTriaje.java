package triaje.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import triaje.biblioteca.LE;
import triaje.modelo.Paciente;
import triaje.modelo.Prioridad;
import triaje.servicio.ServicioTriaje;

/** Vista Swing: captura datos y delega las reglas al servicio. */
@SuppressWarnings("serial") // La ventana no se serializa; el estado solo vive en esta sesión.
public final class VentanaTriaje extends JFrame {
    private static final long serialVersionUID = 1L;
    private final ServicioTriaje servicio = new ServicioTriaje();
    private final JTextField dni = new JTextField(15);
    private final JTextField nombre = new JTextField(15);
    private final JTextField edad = new JTextField(15);
    private final JTextField motivo = new JTextField(15);
    private final JComboBox<Prioridad> prioridad = new JComboBox<>(Prioridad.values());
    private final DefaultTableModel modeloEspera = crearModelo();
    private final DefaultTableModel modeloHistorial = crearModelo();
    private final DefaultTableModel modeloRegistrados = crearModelo();
    private final JLabel resumen = new JLabel();
    private final JLabel siguiente = new JLabel();
    private final JLabel estado = new JLabel("Listo. Registre un paciente o cargue la demostración.");
    private final JLabel[] contadores = new JLabel[5];
    private final JButton atender = new JButton("Atender siguiente");
    private final JButton deshacer = new JButton("Deshacer última atención");
    private final JButton demo = new JButton("Cargar demostración");

    public VentanaTriaje() {
        super("Sistema de triaje por prioridad | Algoritmos y estructuras de datos");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1160, 730);
        setLocationRelativeTo(null);

        JPanel contenido = new JPanel(new BorderLayout(16, 16));
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 18, 12, 18));
        setContentPane(contenido);
        contenido.add(crearCabecera(), BorderLayout.NORTH);
        contenido.add(crearFormulario(), BorderLayout.WEST);
        contenido.add(crearAreaPacientes(), BorderLayout.CENTER);
        contenido.add(estado, BorderLayout.SOUTH);

        atender.addActionListener(e -> atender());
        deshacer.addActionListener(e -> deshacer());
        demo.addActionListener(e -> {
            try {
                servicio.cargarDemostracion();
                actualizar("Demostración cargada. Orden esperado: Luis, José, Marta, Ana, Rosa.");
            } catch (IllegalStateException ex) { LE.mostrarAdvertencia(ex.getMessage()); }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (servicio.getCantidadRegistrados() == 0 || LE.mostrarPreguntaOpcion2(
                        "Los datos solo se guardan durante esta sesión. ¿Desea salir?") == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });
        actualizar(null);
    }

    private JPanel crearCabecera() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JLabel titulo = new JLabel("Triaje por prioridad");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));
        titulo.setForeground(new Color(24, 68, 91));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(new JLabel("Nivel 1 primero · Empates por llegada"), BorderLayout.CENTER);
        resumen.setFont(resumen.getFont().deriveFont(Font.BOLD, 14f));
        panel.add(resumen, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel exterior = new JPanel(new BorderLayout());
        exterior.setPreferredSize(new Dimension(260, 400));
        exterior.setBorder(BorderFactory.createTitledBorder("Registrar paciente"));
        JPanel campos = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 12, 5, 12);
        String[] etiquetas = {"DNI (8 dígitos)", "Nombre completo", "Edad (0 a 120)", "Motivo de consulta", "Prioridad asignada"};
        JComponent[] entradas = {dni, nombre, edad, motivo, prioridad};
        for (int i = 0; i < entradas.length; i++) {
            c.gridy = i * 2;
            campos.add(new JLabel(etiquetas[i]), c);
            c.gridy++;
            campos.add(entradas[i], c);
        }
        prioridad.setSelectedItem(Prioridad.NIVEL_3);
        JButton registrar = new JButton("Registrar paciente");
        registrar.addActionListener(e -> registrar());
        c.gridy = 10;
        c.insets = new Insets(18, 12, 5, 12);
        campos.add(registrar, c);
        JButton limpiar = new JButton("Limpiar campos");
        limpiar.addActionListener(e -> limpiar());
        c.gridy++;
        c.insets = new Insets(5, 12, 5, 12);
        campos.add(limpiar, c);
        exterior.add(campos, BorderLayout.NORTH);
        return exterior;
    }

    private JPanel crearAreaPacientes() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        JPanel superior = new JPanel(new BorderLayout(8, 10));
        JPanel niveles = new JPanel(new GridLayout(1, 5, 8, 0));
        Color[] colores = {new Color(255, 222, 224), new Color(255, 233, 210),
            new Color(255, 245, 202), new Color(224, 241, 223), new Color(220, 235, 252)};
        for (int i = 0; i < contadores.length; i++) {
            contadores[i] = new JLabel("", SwingConstants.CENTER);
            contadores[i].setOpaque(true);
            contadores[i].setBackground(colores[i]);
            contadores[i].setBorder(BorderFactory.createEmptyBorder(12, 3, 12, 3));
            niveles.add(contadores[i]);
        }
        superior.add(niveles, BorderLayout.NORTH);
        siguiente.setBorder(BorderFactory.createEmptyBorder(5, 4, 5, 4));
        superior.add(siguiente, BorderLayout.SOUTH);
        panel.add(superior, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("En espera", crearTabla(modeloEspera));
        pestanas.addTab("Atendidos (último primero)", crearTabla(modeloHistorial));
        pestanas.addTab("Registrados por DNI", crearTabla(modeloRegistrados));
        panel.add(pestanas, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new GridLayout(2, 1, 0, 4));
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        fila1.add(atender);
        fila1.add(deshacer);
        JButton buscar = new JButton("Buscar por DNI");
        buscar.addActionListener(e -> buscar());
        fila1.add(buscar);
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        fila2.add(demo);
        acciones.add(fila1);
        acciones.add(fila2);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private static DefaultTableModel crearModelo() {
        return new DefaultTableModel(new String[]{"Turno", "DNI", "Nombre", "Edad", "Prioridad", "Llegada", "Motivo"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    private JScrollPane crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        // No se habilita ordenamiento visual: la primera fila debe ser el siguiente.
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(95);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(180);
        return new JScrollPane(tabla);
    }

    private void registrar() {
        try {
            int edadIngresada = Integer.parseInt(edad.getText().trim());
            Paciente paciente = servicio.registrar(dni.getText(), nombre.getText(), edadIngresada,
                    motivo.getText(), (Prioridad) prioridad.getSelectedItem());
            limpiar();
            actualizar("Paciente registrado. Turno " + paciente.getTurno() + ": " + paciente.getNombre());
        } catch (NumberFormatException ex) {
            LE.mostrarError("La edad debe ser un número entero entre 0 y 120.");
        } catch (IllegalArgumentException ex) { LE.mostrarError(ex.getMessage()); }
    }

    private void limpiar() {
        dni.setText(""); nombre.setText(""); edad.setText(""); motivo.setText("");
        prioridad.setSelectedItem(Prioridad.NIVEL_3);
        dni.requestFocusInWindow();
    }

    private void atender() {
        Paciente paciente = servicio.atenderSiguiente();
        if (paciente == null) { LE.mostrarAdvertencia("No hay pacientes en espera."); return; }
        actualizar("Atendido: " + paciente.getNombre() + " · Turno " + paciente.getTurno());
    }

    private void deshacer() {
        if (servicio.getCantidadAtendidos() == 0) { return; }
        if (LE.mostrarPreguntaOpcion2("¿Devolver la última atención a la cola?\n"
                + "Se conservarán la prioridad y el turno original.") != JOptionPane.YES_OPTION) { return; }
        Paciente paciente = servicio.deshacerUltimaAtencion();
        actualizar("Atención deshecha. Regresa a espera: " + paciente.getNombre());
    }

    private void buscar() {
        String entrada = LE.leerString("Ingrese el DNI de 8 dígitos:");
        if (entrada == null) { return; }
        try {
            Paciente paciente = servicio.buscar(entrada);
            if (paciente == null) { LE.mostrarAdvertencia("No se encontró ese DNI."); }
            else {
                LE.mostrarResultado(paciente + "\nEstado: "
                        + (servicio.estaEnEspera(paciente) ? "En espera" : "Atendido"));
            }
        } catch (IllegalArgumentException ex) { LE.mostrarError(ex.getMessage()); }
    }

    private void actualizar(String mensaje) {
        llenar(modeloEspera, servicio.getEspera());
        llenar(modeloHistorial, servicio.getHistorial());
        llenar(modeloRegistrados, servicio.getRegistradosPorDni());
        resumen.setText("En espera: " + servicio.getCantidadEspera() + "     |     Atendidos: "
                + servicio.getCantidadAtendidos() + "     |     Registrados: " + servicio.getCantidadRegistrados());
        int[] cantidades = servicio.contarPorPrioridad();
        for (int i = 0; i < cantidades.length; i++) {
            contadores[i].setText("Nivel " + (i + 1) + ": " + cantidades[i]);
        }
        Paciente proximo = servicio.getSiguiente();
        siguiente.setText(proximo == null ? "Siguiente paciente: sin pacientes en espera"
                : "Siguiente: turno " + proximo.getTurno() + " · " + proximo.getNombre()
                + " · Prioridad " + proximo.getPrioridad());
        atender.setEnabled(proximo != null);
        deshacer.setEnabled(servicio.getCantidadAtendidos() > 0);
        demo.setEnabled(servicio.getCantidadRegistrados() == 0);
        if (mensaje != null) { estado.setText(mensaje); }
    }

    private void llenar(DefaultTableModel modelo, Paciente[] pacientes) {
        modelo.setRowCount(0);
        for (Paciente p : pacientes) {
            modelo.addRow(new Object[]{p.getTurno(), p.getDni(), p.getNombre(), p.getEdad(),
                p.getPrioridad(), p.getHoraLlegada(), p.getMotivo()});
        }
    }
}
