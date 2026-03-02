import view.EntregaFrame;
import view.PedidoFrame;
import view.RepartidorFrame;

import javax.swing.*;//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame menu = new JFrame("SpeedFast - Menú Principal");
            menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            menu.setSize(400, 200);
            menu.setLocationRelativeTo(null);

            JButton btnRepartidores = new JButton("Repartidores");
            JButton btnPedidos = new JButton("Pedidos");
            JButton btnEntregas = new JButton("Entregas");

            btnRepartidores.addActionListener(e -> new RepartidorFrame().setVisible(true));
            btnPedidos.addActionListener(e -> new PedidoFrame().setVisible(true));
            btnEntregas.addActionListener(e -> new EntregaFrame().setVisible(true));

            JPanel panel = new JPanel();
            panel.add(btnRepartidores);
            panel.add(btnPedidos);
            panel.add(btnEntregas);

            menu.add(panel);
            menu.setVisible(true);
        });
    }
}
