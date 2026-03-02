package view;
import dao.RepartidorDAO;
import model.Repartidor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class RepartidorFrame extends JFrame {
    private JTextField txtId;
    private JTextField txtNombre;
    private JTable table;
    private DefaultTableModel model;
    private RepartidorDAO repartidorDAO;

    public RepartidorFrame() {
        repartidorDAO = new RepartidorDAO();
        initComponents();
        cargarTabla();
    }

    private void initComponents() {
        setTitle("Gestión de Repartidores");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblId = new JLabel("ID:");
        JLabel lblNombre = new JLabel("Nombre:");

        txtId = new JTextField(5);
        txtId.setEnabled(false);
        txtNombre = new JTextField(20);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        model = new DefaultTableModel(new Object[]{"ID", "Nombre"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel panelForm = new JPanel(new GridLayout(2, 2, 5, 5));
        panelForm.add(lblId);
        panelForm.add(txtId);
        panelForm.add(lblNombre);
        panelForm.add(txtNombre);

        JPanel panelButtons = new JPanel();
        panelButtons.add(btnAgregar);
        panelButtons.add(btnActualizar);
        panelButtons.add(btnEliminar);
        panelButtons.add(btnLimpiar);

        setLayout(new BorderLayout());
        add(panelForm, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);

        // Eventos
        btnAgregar.addActionListener(e -> agregar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int fila = table.getSelectedRow();
                txtId.setText(model.getValueAt(fila, 0).toString());
                txtNombre.setText(model.getValueAt(fila, 1).toString());
            }
        });
    }

    private void cargarTabla() {
        model.setRowCount(0);
        try {
            List<Repartidor> lista = repartidorDAO.readAll();
            for (Repartidor r : lista) {
                model.addRow(new Object[]{r.getId(), r.getNombre()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar repartidores: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarNombre() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void agregar() {
        if (!validarNombre()) {
            return;
        }
        String nombre = txtNombre.getText().trim();
        Repartidor r = new Repartidor(nombre);
        try {
            repartidorDAO.create(r);
            JOptionPane.showMessageDialog(this, "Repartidor agregado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al agregar repartidor: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Selecciona un repartidor para actualizar.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarNombre()) {
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        String nombre = txtNombre.getText().trim();
        Repartidor r = new Repartidor(id, nombre);
        try {
            repartidorDAO.update(r);
            JOptionPane.showMessageDialog(this, "Repartidor actualizado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar repartidor: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Selecciona un repartidor para eliminar.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar el repartidor?", "Confirmación",
                JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                repartidorDAO.delete(id);
                JOptionPane.showMessageDialog(this, "Repartidor eliminado correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiar();
                cargarTabla();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar repartidor: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        table.clearSelection();
    }
}
