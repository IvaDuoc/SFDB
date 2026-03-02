package view;
import dao.EntregaDAO;
import dao.PedidoDAO;
import dao.RepartidorDAO;
import model.Entrega;
import model.Pedido;
import model.Repartidor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class EntregaFrame extends JFrame{
    private JTextField txtId;
    private JComboBox<Pedido> cbPedido;
    private JComboBox<Repartidor> cbRepartidor;
    private JTextField txtFecha; // formato yyyy-MM-dd
    private JTextField txtHora;  // formato HH:mm

    private JTable table;
    private DefaultTableModel model;

    private EntregaDAO entregaDAO;
    private PedidoDAO pedidoDAO;
    private RepartidorDAO repartidorDAO;

    public EntregaFrame() {
        entregaDAO = new EntregaDAO();
        pedidoDAO = new PedidoDAO();
        repartidorDAO = new RepartidorDAO();
        initComponents();
        cargarCombos();
        cargarTabla();
    }

    private void initComponents() {
        setTitle("Gestión de Entregas");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblId = new JLabel("ID:");
        JLabel lblPedido = new JLabel("Pedido:");
        JLabel lblRepartidor = new JLabel("Repartidor:");
        JLabel lblFecha = new JLabel("Fecha (yyyy-MM-dd):");
        JLabel lblHora = new JLabel("Hora (HH:mm):");

        txtId = new JTextField(5);
        txtId.setEnabled(false);
        cbPedido = new JComboBox<>();
        cbRepartidor = new JComboBox<>();
        txtFecha = new JTextField(10);
        txtHora = new JTextField(5);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnRefrescarCombos = new JButton("Refrescar combos");

        model = new DefaultTableModel(
                new Object[]{"ID", "Pedido", "Repartidor", "Fecha", "Hora"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel panelForm = new JPanel(new GridLayout(3, 4, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos de la entrega"));

        panelForm.add(lblId);
        panelForm.add(txtId);
        panelForm.add(lblPedido);
        panelForm.add(cbPedido);
        panelForm.add(lblRepartidor);
        panelForm.add(cbRepartidor);
        panelForm.add(lblFecha);
        panelForm.add(txtFecha);
        panelForm.add(lblHora);
        panelForm.add(txtHora);

        JPanel panelButtons = new JPanel();
        panelButtons.add(btnAgregar);
        panelButtons.add(btnActualizar);
        panelButtons.add(btnEliminar);
        panelButtons.add(btnLimpiar);
        panelButtons.add(btnRefrescarCombos);

        setLayout(new BorderLayout());
        add(panelForm, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnRefrescarCombos.addActionListener(e -> cargarCombos());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int fila = table.getSelectedRow();
                txtId.setText(model.getValueAt(fila, 0).toString());

                int idPedido = Integer.parseInt(model.getValueAt(fila, 1).toString());
                int idRepartidor = Integer.parseInt(model.getValueAt(fila, 2).toString());
                seleccionarPedidoEnCombo(idPedido);
                seleccionarRepartidorEnCombo(idRepartidor);

                txtFecha.setText(model.getValueAt(fila, 3).toString());
                txtHora.setText(model.getValueAt(fila, 4).toString());
            }
        });
    }

    private void cargarCombos() {
        cbPedido.removeAllItems();
        cbRepartidor.removeAllItems();
        try {
            List<Pedido> pedidos = pedidoDAO.readAll();
            for (Pedido p : pedidos) {
                cbPedido.addItem(p);
            }
            List<Repartidor> repartidores = repartidorDAO.readAll();
            for (Repartidor r : repartidores) {
                cbRepartidor.addItem(r);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar combos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarTabla() {
        model.setRowCount(0);
        try {
            List<Entrega> lista = entregaDAO.readAll();
            for (Entrega e : lista) {
                model.addRow(new Object[]{
                        e.getId(),
                        e.getIdPedido(),
                        e.getIdRepartidor(),
                        e.getFecha().toString(),
                        e.getHora().toString()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar entregas: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validar() {
        if (cbPedido.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un pedido.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (cbRepartidor.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un repartidor.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtFecha.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La fecha es obligatoria.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtHora.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La hora es obligatoria.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validar formato fecha/hora
        try {
            LocalDate.parse(txtFecha.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Formato de fecha inválido. Usa yyyy-MM-dd.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            LocalTime.parse(txtHora.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Formato de hora inválido. Usa HH:mm.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void agregar() {
        if (!validar()) return;

        Pedido pedido = (Pedido) cbPedido.getSelectedItem();
        Repartidor repartidor = (Repartidor) cbRepartidor.getSelectedItem();
        LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
        LocalTime hora = LocalTime.parse(txtHora.getText().trim());

        Entrega e = new Entrega(pedido.getId(), repartidor.getId(), fecha, hora);
        try {
            entregaDAO.create(e);
            JOptionPane.showMessageDialog(this,
                    "Entrega registrada correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al registrar entrega: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una entrega para actualizar.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validar()) return;

        int id = Integer.parseInt(txtId.getText());
        Pedido pedido = (Pedido) cbPedido.getSelectedItem();
        Repartidor repartidor = (Repartidor) cbRepartidor.getSelectedItem();
        LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
        LocalTime hora = LocalTime.parse(txtHora.getText().trim());

        Entrega e = new Entrega(id, pedido.getId(), repartidor.getId(), fecha, hora);
        try {
            entregaDAO.update(e);
            JOptionPane.showMessageDialog(this,
                    "Entrega actualizada correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al actualizar entrega: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una entrega para eliminar.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar la entrega?",
                "Confirmación", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                entregaDAO.delete(id);
                JOptionPane.showMessageDialog(this,
                        "Entrega eliminada correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiar();
                cargarTabla();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar entrega: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtFecha.setText("");
        txtHora.setText("");
        table.clearSelection();
    }

    private void seleccionarPedidoEnCombo(int idPedido) {
        for (int i = 0; i < cbPedido.getItemCount(); i++) {
            Pedido p = cbPedido.getItemAt(i);
            if (p.getId() == idPedido) {
                cbPedido.setSelectedIndex(i);
                break;
            }
        }
    }

    private void seleccionarRepartidorEnCombo(int idRepartidor) {
        for (int i = 0; i < cbRepartidor.getItemCount(); i++) {
            Repartidor r = cbRepartidor.getItemAt(i);
            if (r.getId() == idRepartidor) {
                cbRepartidor.setSelectedIndex(i);
                break;
            }
        }
    }
}
