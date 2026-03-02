package view;
import dao.PedidoDAO;
import model.Pedido;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
public class PedidoFrame extends JFrame{
    private JTextField txtId;
    private JTextField txtDireccion;
    private JComboBox<String> cbTipo;
    private JComboBox<String> cbEstado;

    private JComboBox<String> cbFiltroTipo;
    private JComboBox<String> cbFiltroEstado;

    private JTable table;
    private DefaultTableModel model;
    private PedidoDAO pedidoDAO;

    public PedidoFrame() {
        pedidoDAO = new PedidoDAO();
        initComponents();
        cargarTabla();
    }

    private void initComponents() {
        setTitle("Gestión de Pedidos");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblId = new JLabel("ID:");
        JLabel lblDireccion = new JLabel("Dirección:");
        JLabel lblTipo = new JLabel("Tipo:");
        JLabel lblEstado = new JLabel("Estado:");

        txtId = new JTextField(5);
        txtId.setEnabled(false);
        txtDireccion = new JTextField(25);

        cbTipo = new JComboBox<>(new String[]{"COMIDA", "ENCOMIENDA", "EXPRESS"});
        cbEstado = new JComboBox<>(new String[]{"PENDIENTE", "ENREPARTO", "ENTREGADO"});

        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        // Filtros
        JLabel lblFiltroTipo = new JLabel("Filtrar por Tipo:");
        JLabel lblFiltroEstado = new JLabel("Filtrar por Estado:");

        cbFiltroTipo = new JComboBox<>(new String[]{"", "COMIDA", "ENCOMIENDA", "EXPRESS"});
        cbFiltroEstado = new JComboBox<>(new String[]{"", "PENDIENTE", "ENREPARTO", "ENTREGADO"});

        JButton btnAplicarFiltro = new JButton("Aplicar filtro");
        JButton btnLimpiarFiltro = new JButton("Limpiar filtro");

        model = new DefaultTableModel(
                new Object[]{"ID", "Dirección", "Tipo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // Panel formulario
        JPanel panelForm = new JPanel(new GridLayout(2, 4, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del pedido"));
        panelForm.add(lblId);
        panelForm.add(txtId);
        panelForm.add(lblDireccion);
        panelForm.add(txtDireccion);
        panelForm.add(lblTipo);
        panelForm.add(cbTipo);
        panelForm.add(lblEstado);
        panelForm.add(cbEstado);

        // Panel botones CRUD
        JPanel panelButtons = new JPanel();
        panelButtons.add(btnAgregar);
        panelButtons.add(btnActualizar);
        panelButtons.add(btnEliminar);
        panelButtons.add(btnLimpiar);

        // Panel filtros
        JPanel panelFiltros = new JPanel();
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        panelFiltros.add(lblFiltroTipo);
        panelFiltros.add(cbFiltroTipo);
        panelFiltros.add(lblFiltroEstado);
        panelFiltros.add(cbFiltroEstado);
        panelFiltros.add(btnAplicarFiltro);
        panelFiltros.add(btnLimpiarFiltro);

        setLayout(new BorderLayout());
        add(panelForm, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);
        add(panelFiltros, BorderLayout.WEST);

        // Eventos
        btnAgregar.addActionListener(e -> agregar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        btnAplicarFiltro.addActionListener(e -> aplicarFiltro());
        btnLimpiarFiltro.addActionListener(e -> {
            cbFiltroTipo.setSelectedIndex(0);
            cbFiltroEstado.setSelectedIndex(0);
            cargarTabla();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int fila = table.getSelectedRow();
                txtId.setText(model.getValueAt(fila, 0).toString());
                txtDireccion.setText(model.getValueAt(fila, 1).toString());
                cbTipo.setSelectedItem(model.getValueAt(fila, 2).toString());
                cbEstado.setSelectedItem(model.getValueAt(fila, 3).toString());
            }
        });
    }

    private void cargarTabla() {
        model.setRowCount(0);
        try {
            List<Pedido> lista = pedidoDAO.readAll();
            for (Pedido p : lista) {
                model.addRow(new Object[]{
                        p.getId(),
                        p.getDireccion(),
                        p.getTipo(),
                        p.getEstado()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar pedidos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validar() {
        String direccion = txtDireccion.getText().trim();
        if (direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La dirección es obligatoria.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (cbTipo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un tipo.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (cbEstado.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Debes seleccionar un estado.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void agregar() {
        if (!validar()) return;

        Pedido p = new Pedido(
                txtDireccion.getText().trim(),
                cbTipo.getSelectedItem().toString(),
                cbEstado.getSelectedItem().toString()
        );
        try {
            pedidoDAO.create(p);
            JOptionPane.showMessageDialog(this,
                    "Pedido agregado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al agregar pedido: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un pedido para actualizar.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validar()) return;

        int id = Integer.parseInt(txtId.getText());
        Pedido p = new Pedido(
                id,
                txtDireccion.getText().trim(),
                cbTipo.getSelectedItem().toString(),
                cbEstado.getSelectedItem().toString()
        );
        try {
            pedidoDAO.update(p);
            JOptionPane.showMessageDialog(this,
                    "Pedido actualizado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al actualizar pedido: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un pedido para eliminar.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar el pedido?",
                "Confirmación", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                pedidoDAO.delete(id);
                JOptionPane.showMessageDialog(this,
                        "Pedido eliminado correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiar();
                cargarTabla();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar pedido: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtDireccion.setText("");
        cbTipo.setSelectedIndex(0);
        cbEstado.setSelectedIndex(0);
        table.clearSelection();
    }

    private void aplicarFiltro() {
        String estado = cbFiltroEstado.getSelectedItem() != null
                ? cbFiltroEstado.getSelectedItem().toString()
                : "";
        String tipo = cbFiltroTipo.getSelectedItem() != null
                ? cbFiltroTipo.getSelectedItem().toString()
                : "";

        if (estado.isBlank()) estado = null;
        if (tipo.isBlank()) tipo = null;

        model.setRowCount(0);
        try {
            List<Pedido> lista = pedidoDAO.readByFiltro(estado, tipo);
            for (Pedido p : lista) {
                model.addRow(new Object[]{
                        p.getId(),
                        p.getDireccion(),
                        p.getTipo(),
                        p.getEstado()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al aplicar filtro: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
