package parklibre.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import parklibre.excepciones.FechaInvalidaException;
import parklibre.excepciones.ParqueaderoException;
import parklibre.modelo.RecaudoPorTipo;
import parklibre.modelo.TipoVehiculo;
import parklibre.modelo.Vehiculo;
import parklibre.servicio.ParqueaderoServicio;

/**
 * Ventana principal de ParkLibre.
 *
 * Solo muestra y captura datos: no tiene reglas de negocio ni SQL. Para todo usa
 * {@link ParqueaderoServicio} y las clases del modelo. Las excepciones se muestran como
 * mensaje dentro de la ventana, sin cerrarla.
 *
 * @author Santiago Rodriguez
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String ESTUDIANTE = "Santiago Rodriguez";
    private static final String PATRON_FECHA_HORA = "yyyy-MM-dd HH:mm";
    private static final Color COLOR_ERROR = new Color(176, 0, 32);
    private static final Color COLOR_OK = new Color(0, 110, 50);

    private final ParqueaderoServicio servicio;

    // ---------- Formulario (R6 guardar / R7 editar)
    private final JComboBox<TipoVehiculo> cbTipo = new JComboBox<>(TipoVehiculo.values());
    private final JTextField txtIdentificador = new JTextField(12);
    private final JLabel lblFormato = new JLabel();
    private final JTextField txtPropietario = new JTextField(16);
    private final JSpinner spIngreso = crearSelectorFechaHora();
    private final JCheckBox chkSalida = new JCheckBox("Salida:");
    private final JSpinner spSalida = crearSelectorFechaHora();
    private final JCheckBox chkLavado = new JCheckBox("Solicitar lavado");
    private final JLabel lblModo = new JLabel();

    private final JButton btnRegistrar = new JButton("Registrar nuevo");
    private final JButton btnGuardarCambios = new JButton("Guardar cambios");
    private final JButton btnRegistrarSalida = new JButton("Registrar salida...");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnLimpiar = new JButton("Limpiar formulario");

    // ---------- Tabla de registros (R5 ver)
    private final VehiculoTableModel modeloRegistros = new VehiculoTableModel();
    private final JTable tablaRegistros = new JTable(modeloRegistros);

    // ---------- Consulta a) vehículos dentro (R9)
    private final DefaultTableModel modeloDentro =
            modeloSoloLectura("Tipo", "Identificador", "Propietario", "Fecha y hora de ingreso");
    private final JTable tablaDentro = new JTable(modeloDentro);
    private final JLabel lblDentro = new JLabel(" ");
    private final JButton btnConsultarDentro = new JButton("Consultar vehículos dentro");

    // ---------- Consulta b) recaudo por tipo en un día (R9)
    private final JSpinner spDia = crearSelectorFecha();
    private final JButton btnConsultarRecaudo = new JButton("Consultar recaudo");
    private final DefaultTableModel modeloRecaudo =
            modeloSoloLectura("Tipo", "Vehículos que salieron", "Parqueo", "Lavado", "Total recaudado");
    private final JTable tablaRecaudo = new JTable(modeloRecaudo);
    private final JLabel lblTotalDia = new JLabel(" ");
    private LocalDate diaConsultado;

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JLabel lblEstado = new JLabel(" ");

    /** Registro cargado en el formulario para editarlo (null = registro nuevo). */
    private Vehiculo seleccionado;

    public VentanaPrincipal(ParqueaderoServicio servicio) {
        super("Parqueadero ParkLibre - " + ESTUDIANTE);
        this.servicio = servicio;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 6));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearPestanas(), BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);

        nombrarComponentes();
        configurarEventos();
        limpiarFormulario(true);

        setSize(1280, 700);
        setMinimumSize(new Dimension(1050, 600));
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  Construcción de la interfaz
    // =====================================================================

    private JPanel crearEncabezado() {
        JLabel titulo = new JLabel("Parqueadero ParkLibre");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitulo = new JLabel("Carros, motos y bicicletas  |  Estudiante: " + ESTUDIANTE
                + "  |  Programación 1 - Parcial tercer corte (Variante 1)");
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        panel.add(titulo);
        panel.add(subtitulo);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel campos = new JPanel(new GridBagLayout());
        int fila = 0;
        agregarFila(campos, fila++, new JLabel("Tipo de vehículo:"), cbTipo);
        agregarFila(campos, fila++, new JLabel("Identificador:"), txtIdentificador);
        lblFormato.setForeground(Color.GRAY);
        agregarFila(campos, fila++, new JLabel(""), lblFormato);
        agregarFila(campos, fila++, new JLabel("Propietario:"), txtPropietario);
        agregarFila(campos, fila++, new JLabel("Ingreso:"), spIngreso);
        agregarFila(campos, fila++, chkSalida, spSalida);
        agregarFila(campos, fila++, new JLabel("Lavado:"), chkLavado);
        JLabel ayuda = new JLabel("<html><small>Fechas en formato aaaa-mm-dd hh:mm. Puede escribirlas "
                + "o usar las flechas.<br>Deje \"Salida\" sin marcar si el vehículo sigue dentro.</small></html>");
        ayuda.setForeground(Color.DARK_GRAY);
        agregarFila(campos, fila++, new JLabel(""), ayuda);

        lblModo.setFont(lblModo.getFont().deriveFont(Font.BOLD));
        JPanel botones = new JPanel(new GridLayout(3, 2, 6, 6));
        botones.add(btnRegistrar);
        botones.add(btnGuardarCambios);
        botones.add(btnRegistrarSalida);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JPanel panel = new JPanel(new BorderLayout(6, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 10, 0, 0),
                BorderFactory.createTitledBorder("Registro de vehículo")));
        panel.add(campos, BorderLayout.NORTH);
        JPanel abajo = new JPanel(new BorderLayout(6, 8));
        abajo.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 6));
        abajo.add(lblModo, BorderLayout.NORTH);
        abajo.add(botones, BorderLayout.CENTER);
        JPanel contenedorAbajo = new JPanel(new BorderLayout());
        contenedorAbajo.add(abajo, BorderLayout.NORTH);   // los botones conservan su alto normal
        panel.add(contenedorAbajo, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(400, 10));
        return panel;
    }

    private static void agregarFila(JPanel panel, int fila, JComponent etiqueta, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.insets = new Insets(4, 6, 4, 6);
        g.gridx = 0;
        g.anchor = GridBagConstraints.LINE_END;
        panel.add(etiqueta, g);
        g.gridx = 1;
        g.weightx = 1;
        g.anchor = GridBagConstraints.LINE_START;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, g);
    }

    private JTabbedPane crearPestanas() {
        // Pestaña 1: todos los registros
        tablaRegistros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaRegistros.setRowHeight(24);
        tablaRegistros.getTableHeader().setReorderingAllowed(false);
        alinearDerecha(tablaRegistros, 0, 7, 8, 9);
        int[] anchos = {40, 75, 85, 140, 120, 120, 70, 80, 85, 95};
        for (int i = 0; i < anchos.length; i++) {
            tablaRegistros.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        JPanel registros = new JPanel(new BorderLayout(4, 4));
        registros.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        registros.add(new JLabel("Seleccione una fila para cargarla en el formulario: editarla, "
                + "registrar su salida o eliminarla."), BorderLayout.NORTH);
        registros.add(new JScrollPane(tablaRegistros), BorderLayout.CENTER);

        // Pestaña 2: consulta a)
        tablaDentro.setRowHeight(24);
        JPanel barraDentro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraDentro.add(btnConsultarDentro);
        barraDentro.add(lblDentro);
        JPanel dentro = new JPanel(new BorderLayout(4, 4));
        dentro.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        dentro.add(barraDentro, BorderLayout.NORTH);
        dentro.add(new JScrollPane(tablaDentro), BorderLayout.CENTER);

        // Pestaña 3: consulta b)
        tablaRecaudo.setRowHeight(24);
        alinearDerecha(tablaRecaudo, 1, 2, 3, 4);
        JPanel barraRecaudo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraRecaudo.add(new JLabel("Día (aaaa-mm-dd):"));
        ((JSpinner.DefaultEditor) spDia.getEditor()).getTextField().setColumns(8);
        barraRecaudo.add(spDia);
        barraRecaudo.add(btnConsultarRecaudo);
        barraRecaudo.add(new JLabel("  Se cobra al salir: cuenta la fecha de salida."));
        lblTotalDia.setFont(lblTotalDia.getFont().deriveFont(Font.BOLD, 16f));
        JPanel recaudo = new JPanel(new BorderLayout(4, 4));
        recaudo.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        recaudo.add(barraRecaudo, BorderLayout.NORTH);
        recaudo.add(new JScrollPane(tablaRecaudo), BorderLayout.CENTER);
        recaudo.add(lblTotalDia, BorderLayout.SOUTH);

        pestanas.addTab("Registros guardados", registros);
        pestanas.addTab("Consulta a) Vehículos dentro", dentro);
        pestanas.addTab("Consulta b) Recaudo por tipo en un día", recaudo);
        pestanas.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        return pestanas;
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 12, 6, 12)));
        panel.add(lblEstado, BorderLayout.CENTER);
        return panel;
    }

    /** Nombres de los componentes (sirven para pruebas automáticas de la interfaz). */
    private void nombrarComponentes() {
        cbTipo.setName("tipo");
        txtIdentificador.setName("identificador");
        txtPropietario.setName("propietario");
        spIngreso.setName("ingreso");
        chkSalida.setName("chkSalida");
        spSalida.setName("salida");
        chkLavado.setName("lavado");
        btnRegistrar.setName("btnRegistrar");
        btnGuardarCambios.setName("btnGuardarCambios");
        btnRegistrarSalida.setName("btnRegistrarSalida");
        btnEliminar.setName("btnEliminar");
        btnLimpiar.setName("btnLimpiar");
        tablaRegistros.setName("tablaRegistros");
        tablaDentro.setName("tablaDentro");
        tablaRecaudo.setName("tablaRecaudo");
        spDia.setName("dia");
        btnConsultarDentro.setName("btnConsultarDentro");
        btnConsultarRecaudo.setName("btnConsultarRecaudo");
        lblTotalDia.setName("lblTotalDia");
        lblEstado.setName("lblEstado");
        pestanas.setName("pestanas");
    }

    private void configurarEventos() {
        cbTipo.addActionListener(e -> actualizarCamposSegunTipo());
        chkSalida.addActionListener(e -> spSalida.setEnabled(chkSalida.isSelected()));
        btnRegistrar.addActionListener(e -> registrarNuevo());
        btnGuardarCambios.addActionListener(e -> guardarCambios());
        btnRegistrarSalida.addActionListener(e -> registrarSalida());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> {
            limpiarFormulario(true);
            informar("Formulario listo para un registro nuevo.");
        });
        btnConsultarDentro.addActionListener(e -> consultarDentro());
        btnConsultarRecaudo.addActionListener(e -> consultarRecaudo());
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedIndex() == 1) {
                consultarDentro();
            }
        });
        tablaRegistros.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaRegistros.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                cargarEnFormulario(modeloRegistros.getVehiculo(fila));
            }
        });
    }

    // =====================================================================
    //  Acciones
    // =====================================================================

    /** R6: registra un vehículo nuevo con el tipo elegido. */
    private void registrarNuevo() {
        try {
            Vehiculo v = servicio.registrar(tipoElegido(), txtIdentificador.getText(), txtPropietario.getText(),
                    leerFechaHora(spIngreso, "fecha de ingreso"), leerSalidaDelFormulario(),
                    chkLavado.isSelected());
            refrescarTodo();
            limpiarFormulario(false);
            informar("Registro N° " + v.getId() + " guardado: " + v + ".");
            if (v.estaDentro()) {
                JOptionPane.showMessageDialog(this, "Ingreso registrado:\n" + v + "\nIngreso: "
                        + Formato.fecha(v.getFechaIngreso())
                        + (v.isLavadoSolicitado() ? "\nCon servicio de lavado." : ""),
                        "Ingreso registrado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                mostrarCobro(v, "Vehículo registrado");
            }
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    /** R7: guarda los cambios del registro seleccionado. */
    private void guardarCambios() {
        if (seleccionado == null) {
            avisar("Primero seleccione en la tabla el registro que desea editar.");
            return;
        }
        try {
            Vehiculo v = servicio.actualizar(seleccionado.getId(), tipoElegido(), txtIdentificador.getText(),
                    txtPropietario.getText(), leerFechaHora(spIngreso, "fecha de ingreso"),
                    leerSalidaDelFormulario(), chkLavado.isSelected());
            refrescarTodo();
            seleccionarEnTabla(v.getId());
            informar("Cambios guardados en el registro N° " + v.getId() + ": " + v + ".");
            if (v.estaDentro()) {
                JOptionPane.showMessageDialog(this, "Cambios guardados:\n" + v + "\n(sigue dentro del parqueadero)",
                        "Cambios guardados", JOptionPane.INFORMATION_MESSAGE);
            } else {
                mostrarCobro(v, "Cambios guardados");
            }
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    /** Registra la salida del vehículo seleccionado y muestra el cobro. */
    private void registrarSalida() {
        if (seleccionado == null) {
            avisar("Seleccione en la tabla el vehículo que va a salir.");
            return;
        }
        JSpinner selector = crearSelectorFechaHora();
        selector.setName("salidaDialogo");
        selector.setValue(aDate(sugerirSalida(seleccionado)));
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JLabel("<html>Vehículo: <b>" + seleccionado + "</b><br>Ingreso: "
                + Formato.fecha(seleccionado.getFechaIngreso())
                + "<br><br>Fecha y hora de salida (aaaa-mm-dd hh:mm):</html>"), BorderLayout.NORTH);
        panel.add(selector, BorderLayout.CENTER);
        int respuesta = JOptionPane.showConfirmDialog(this, panel, "Registrar salida",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Vehiculo v = servicio.registrarSalida(seleccionado.getId(), leerFechaHora(selector, "fecha de salida"));
            refrescarTodo();
            seleccionarEnTabla(v.getId());
            informar("Salida registrada: " + v + ". Total a pagar " + Formato.pesos(v.calcularTotal()) + ".");
            mostrarCobro(v, "Salida registrada");
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    /** R8: elimina el registro seleccionado, con confirmación previa. */
    private void eliminar() {
        if (seleccionado == null) {
            avisar("Seleccione en la tabla el registro que desea eliminar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar el registro N° " + seleccionado.getId() + "?\n" + seleccionado
                        + "\nIngreso: " + Formato.fecha(seleccionado.getFechaIngreso()),
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            informar("Eliminación cancelada.");
            return;
        }
        try {
            int id = seleccionado.getId();
            servicio.eliminar(id);
            refrescarTodo();
            limpiarFormulario(true);
            informar("Registro N° " + id + " eliminado.");
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    /** R9 - consulta a): vehículos que están dentro en este momento, con su tipo y hora de ingreso. */
    private void consultarDentro() {
        try {
            List<Vehiculo> dentro = servicio.vehiculosDentro();
            modeloDentro.setRowCount(0);
            for (Vehiculo v : dentro) {
                modeloDentro.addRow(new Object[] {
                    v.getTipo().getNombre(), v.getIdentificador(), v.getPropietario(),
                    Formato.fecha(v.getFechaIngreso())
                });
            }
            lblDentro.setText("Hay " + dentro.size() + " vehículo(s) dentro del parqueadero.");
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    /** R9 - consulta b): total recaudado por tipo de vehículo en el día elegido. */
    private void consultarRecaudo() {
        try {
            LocalDate dia = leerFechaHora(spDia, "fecha del día").toLocalDate();
            List<RecaudoPorTipo> recaudos = servicio.recaudoPorTipo(dia);
            modeloRecaudo.setRowCount(0);
            long totalDia = 0;
            for (RecaudoPorTipo r : recaudos) {
                modeloRecaudo.addRow(new Object[] {
                    r.getTipo().getNombre(), r.getCantidad(), Formato.pesos(r.getTotalParqueo()),
                    Formato.pesos(r.getTotalLavado()), Formato.pesos(r.getTotal())
                });
                totalDia += r.getTotal();
            }
            diaConsultado = dia;
            lblTotalDia.setText("Total recaudado el " + dia + ": " + Formato.pesos(totalDia));
            informar("Consulta de recaudo del " + dia + " realizada.");
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    // =====================================================================
    //  Apoyo
    // =====================================================================

    /** Recarga la tabla de registros (y las consultas abiertas) desde la base de datos. */
    public void refrescarTodo() {
        try {
            modeloRegistros.setVehiculos(servicio.listarTodos());
            consultarDentro();
            if (diaConsultado != null) {
                spDia.setValue(aDate(diaConsultado.atStartOfDay()));
                consultarRecaudo();
            }
        } catch (ParqueaderoException e) {
            mostrarError(e);
        }
    }

    private void cargarEnFormulario(Vehiculo v) {
        seleccionado = v;
        cbTipo.setSelectedItem(v.getTipo());
        txtIdentificador.setText(v.getIdentificador());
        txtPropietario.setText(v.getPropietario());
        spIngreso.setValue(aDate(v.getFechaIngreso()));
        chkSalida.setSelected(!v.estaDentro());
        spSalida.setValue(aDate(v.estaDentro() ? v.getFechaIngreso() : v.getFechaSalida()));
        spSalida.setEnabled(chkSalida.isSelected());
        chkLavado.setSelected(v.isLavadoSolicitado());
        actualizarModo();
    }

    /**
     * Deja el formulario listo para un registro nuevo.
     * @param reiniciarFechas si es false conserva el tipo y las fechas (útil para varios registros seguidos).
     */
    private void limpiarFormulario(boolean reiniciarFechas) {
        seleccionado = null;
        tablaRegistros.clearSelection();
        txtIdentificador.setText("");
        txtPropietario.setText("");
        chkSalida.setSelected(false);
        spSalida.setEnabled(false);
        chkLavado.setSelected(false);
        if (reiniciarFechas) {
            cbTipo.setSelectedIndex(0);
            Date ahora = new Date();
            spIngreso.setValue(ahora);
            spSalida.setValue(ahora);
        }
        actualizarCamposSegunTipo();
        actualizarModo();
    }

    /** R6: los campos que solo aplican a un tipo se habilitan según el tipo elegido. */
    private void actualizarCamposSegunTipo() {
        TipoVehiculo tipo = tipoElegido();
        chkLavado.setEnabled(tipo.admiteLavado());
        if (!tipo.admiteLavado()) {
            chkLavado.setSelected(false);
            chkLavado.setText("No aplica a " + tipo.getNombre().toLowerCase());
        } else {
            chkLavado.setText("Solicitar lavado");
        }
        lblFormato.setText("Ejemplo de identificador: " + tipo.getEjemploIdentificador());
    }

    private void actualizarModo() {
        boolean editando = seleccionado != null;
        btnGuardarCambios.setEnabled(editando);
        btnRegistrarSalida.setEnabled(editando);
        btnEliminar.setEnabled(editando);
        lblModo.setText(editando
                ? "Editando registro N° " + seleccionado.getId() + " (" + seleccionado.getIdentificador() + ")"
                : "Registro nuevo");
    }

    private void seleccionarEnTabla(int id) {
        int fila = modeloRegistros.buscarFila(id);
        if (fila >= 0) {
            tablaRegistros.setRowSelectionInterval(fila, fila);
            tablaRegistros.scrollRectToVisible(tablaRegistros.getCellRect(fila, 0, true));
        }
    }

    private TipoVehiculo tipoElegido() {
        return (TipoVehiculo) cbTipo.getSelectedItem();
    }

    private LocalDateTime leerSalidaDelFormulario() throws FechaInvalidaException {
        return chkSalida.isSelected() ? leerFechaHora(spSalida, "fecha de salida") : null;
    }

    /** Si ya salió propone su salida; si no, la hora actual (o la de ingreso si la actual no sirve). */
    private static LocalDateTime sugerirSalida(Vehiculo v) {
        if (!v.estaDentro()) {
            return v.getFechaSalida();
        }
        LocalDateTime ahora = LocalDateTime.now();
        boolean ahoraSirve = ahora.isAfter(v.getFechaIngreso())
                && ahora.toLocalDate().equals(v.getFechaIngreso().toLocalDate());
        return ahoraSirve ? ahora : v.getFechaIngreso();
    }

    private void mostrarCobro(Vehiculo v, String titulo) {
        String mensaje = "<html><b>" + v + "</b><br><br>"
                + "Ingreso: " + Formato.fecha(v.getFechaIngreso()) + "<br>"
                + "Salida: " + Formato.fecha(v.getFechaSalida()) + "<br>"
                + "Tiempo: " + Formato.duracion(v.getMinutosEstadia()) + "<br><br>"
                + "Parqueo: " + Formato.pesos(v.calcularParqueo()) + "<br>"
                + "Lavado: " + Formato.pesos(v.calcularLavado()) + "<br><br>"
                + "<b>TOTAL A PAGAR: " + Formato.pesos(v.calcularTotal()) + "</b></html>";
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Muestra una excepción como mensaje dentro de la ventana, sin cerrarla. */
    public void mostrarError(ParqueaderoException e) {
        lblEstado.setForeground(COLOR_ERROR);
        lblEstado.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        JOptionPane.showMessageDialog(this, e.getMessage(), e.getClass().getSimpleName(),
                JOptionPane.ERROR_MESSAGE);
    }

    private void avisar(String mensaje) {
        lblEstado.setForeground(COLOR_ERROR);
        lblEstado.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    private void informar(String mensaje) {
        lblEstado.setForeground(COLOR_OK);
        lblEstado.setText(mensaje);
    }

    // ---------- selectores de fecha

    private static JSpinner crearSelectorFechaHora() {
        return crearSelector(PATRON_FECHA_HORA, Calendar.MINUTE);
    }

    private static JSpinner crearSelectorFecha() {
        return crearSelector("yyyy-MM-dd", Calendar.DAY_OF_MONTH);
    }

    private static JSpinner crearSelector(String patron, int campo) {
        JSpinner selector = new JSpinner(new SpinnerDateModel(new Date(), null, null, campo));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(selector, patron);
        editor.getFormat().setLenient(false);
        selector.setEditor(editor);
        return selector;
    }

    /** Lee la fecha escrita en un selector; si no tiene el formato correcto lanza FechaInvalidaException. */
    private static LocalDateTime leerFechaHora(JSpinner selector, String campo) throws FechaInvalidaException {
        try {
            selector.commitEdit();
        } catch (ParseException e) {
            throw new FechaInvalidaException("La " + campo + " escrita no es válida. Use el formato "
                    + "aaaa-mm-dd hh:mm (ej. 2026-11-20 08:10).");
        }
        return LocalDateTime.ofInstant(((Date) selector.getValue()).toInstant(), ZoneId.systemDefault());
    }

    private static Date aDate(LocalDateTime fecha) {
        return Date.from(fecha.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static DefaultTableModel modeloSoloLectura(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static void alinearDerecha(JTable tabla, int... columnas) {
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : columnas) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(derecha);
        }
    }
}
