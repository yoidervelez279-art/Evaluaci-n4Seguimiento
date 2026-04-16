import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.*;

import modelos.RegistroTemperatura;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import servicios.TemperaturaServicio;

import datechooser.beans.DateChooserCombo;

public class FrmTemperaturas extends JFrame {

    private DateChooserCombo dccDesde, dccHasta;
    private JTabbedPane tpTemperaturas;
    private JPanel pnlGrafica;
    private JPanel pnlEstadisticas;

    private List<RegistroTemperatura> datos;

    public FrmTemperaturas() {

        setTitle("Temperaturas por Ciudad");
        setSize(700, 400);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tb = new JToolBar();

        JButton btnGraficar = new JButton("Graficar");
        btnGraficar.addActionListener(e -> btnGraficarClick());
        tb.add(btnGraficar);

        JButton btnEstadisticas = new JButton("Estadísticas");
        btnEstadisticas.addActionListener(e -> btnEstadisticasClick());
        tb.add(btnEstadisticas);

        JPanel pnlPrincipal = new JPanel();
        pnlPrincipal.setLayout(new BoxLayout(pnlPrincipal, BoxLayout.Y_AXIS));

        JPanel pnlFechas = new JPanel();
        pnlFechas.setLayout(null);
        pnlFechas.setPreferredSize(new Dimension(700, 50));
        pnlFechas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setBounds(10, 10, 50, 25);
        pnlFechas.add(lblDesde);

        dccDesde = new DateChooserCombo();
        dccDesde.setBounds(60, 10, 120, 25);
        pnlFechas.add(dccDesde);

        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setBounds(200, 10, 50, 25);
        pnlFechas.add(lblHasta);

        dccHasta = new DateChooserCombo();
        dccHasta.setBounds(250, 10, 120, 25);
        pnlFechas.add(dccHasta);

        pnlGrafica = new JPanel();
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        pnlEstadisticas = new JPanel();

        tpTemperaturas = new JTabbedPane();
        tpTemperaturas.addTab("Gráfica", spGrafica);
        tpTemperaturas.addTab("Estadísticas", pnlEstadisticas);

        pnlPrincipal.add(pnlFechas);
        pnlPrincipal.add(tpTemperaturas);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlPrincipal, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String ruta = System.getProperty("user.dir") + "/src/datos/temperaturas.csv";
        datos = TemperaturaServicio.getDatos(ruta);
    }

    private void btnGraficarClick() {

        if (datos == null || datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos cargados");
            return;
        }

        var filtrados = datos;

        var promedios = TemperaturaServicio.promedioPorCiudad(filtrados);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        promedios.forEach((ciudad, promedio) -> {
            dataset.addValue(promedio, "Temperatura", ciudad);
        });

        JFreeChart chart = ChartFactory.createBarChart(
                "Promedio de temperatura por ciudad",
                "Ciudad",
                "Temperatura",
                dataset
        );

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(600, 400));

        pnlGrafica.removeAll();
        pnlGrafica.setLayout(new BorderLayout());
        pnlGrafica.add(panel, BorderLayout.CENTER);
        pnlGrafica.revalidate();
    }

    private void btnEstadisticasClick() {

        if (datos == null || datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos cargados");
            return;
        }

        var max = datos.stream().max((a, b) -> Double.compare(a.getTemperatura(), b.getTemperatura()));
        var min = datos.stream().min((a, b) -> Double.compare(a.getTemperatura(), b.getTemperatura()));

        pnlEstadisticas.removeAll();
        pnlEstadisticas.setLayout(new BoxLayout(pnlEstadisticas, BoxLayout.Y_AXIS));

        max.ifPresent(m -> pnlEstadisticas.add(
                new JLabel("Más caliente: " + m.getCiudad() + " (" + m.getTemperatura() + "°C)")
        ));

        min.ifPresent(m -> pnlEstadisticas.add(
                new JLabel("Más fría: " + m.getCiudad() + " (" + m.getTemperatura() + "°C)")
        ));

        pnlEstadisticas.revalidate();
    }
}