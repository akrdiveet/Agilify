package agilify;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.PieSectionEntity;
import org.jfree.chart.entity.CategoryItemEntity;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.ChartMouseEvent;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;

public class GroomingUI extends JPanel {

    private String chartType = "Pie"; // GLOBAL TOGGLE

    private JPanel chartsRow; // container for both charts

    public GroomingUI() {

        setLayout(new BorderLayout());
        setBackground(Color.decode("#F5F5F5"));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("Grooming");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.add(heading, BorderLayout.WEST);

        // GLOBAL CHART TYPE TOGGLE (top-right)
        String[] options = {"Pie", "Bar"};
        JComboBox<String> typeSelector = new JComboBox<>(options);
        typeSelector.setSelectedItem("Pie");

        typeSelector.addActionListener(e -> {
            chartType = typeSelector.getSelectedItem().toString();
            refreshCharts();
        });

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightHeader.setOpaque(false);
        rightHeader.add(new JLabel("Chart Type: "));
        rightHeader.add(typeSelector);

        header.add(rightHeader, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // MAIN SCROLL AREA
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // CHART ROW PANEL
        chartsRow = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsRow.setOpaque(false);
        chartsRow.setBorder(new EmptyBorder(20, 20, 20, 20));

        content.add(chartsRow);

        refreshCharts(); // FIRST DRAW
    }

    private void refreshCharts() {
        chartsRow.removeAll();

        chartsRow.add(createChartCard("Sprint Ready vs Not Ready"));
        chartsRow.add(createChartCard("User Stories by Effort Level"));

        chartsRow.revalidate();
        chartsRow.repaint();
    }


    private JPanel createChartCard(String title) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        card.add(lbl, BorderLayout.NORTH);

        JFreeChart chart;

        if (title.contains("Sprint Ready")) {
            chart = chartType.equals("Pie") ?
                    sprintReadyPieChart() :
                    sprintReadyBarChart();
        } else {
            chart = chartType.equals("Pie") ?
                    effortPieChart() :
                    effortBarChart();
        }

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(500, 350));
        panel.setDisplayToolTips(true);

        addChartClickListener(panel);

        card.add(panel, BorderLayout.CENTER);
        return card;
    }

    // PIE: Sprint Ready vs Not Ready
    private JFreeChart sprintReadyPieChart() {
        DefaultPieDataset data = new DefaultPieDataset();

        int ready = getCount("WHERE Status='Sprint Ready'");
        int notReady = getCount("WHERE Status!='Sprint Ready'");

        if (ready > 0)
            data.setValue("Sprint Ready", ready);

        if (notReady > 0)
            data.setValue("Not Ready", notReady);

        if (data.getItemCount() == 0)
            return noDataChart("No sprint readiness data");

        JFreeChart chart = ChartFactory.createPieChart("", data, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getPlot().setBackgroundPaint(Color.LIGHT_GRAY);
        return chart;
    }

    // BAR: Sprint Ready vs Not Ready
    private JFreeChart sprintReadyBarChart() {
        DefaultCategoryDataset data = new DefaultCategoryDataset();

        int ready = getCount("WHERE Status='Sprint Ready'");
        int notReady = getCount("WHERE Status!='Sprint Ready'");

        if (ready > 0)
            data.addValue(ready, "Stories", "Sprint Ready");

        if (notReady > 0)
            data.addValue(notReady, "Stories", "Not Ready");

        if (data.getColumnCount() == 0)
            return noDataChart("No sprint readiness data");

        JFreeChart chart = ChartFactory.createBarChart("", "Status", "Count", data);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getPlot().setBackgroundPaint(Color.LIGHT_GRAY);
        return chart;
    }

    // PIE: Effort Level Distribution
    private JFreeChart effortPieChart() {
        DefaultPieDataset data = new DefaultPieDataset();
        int[] levels = {1,2,3,5,8,13};

        for (int lvl : levels) {
            int c = getCount("WHERE EffortLevel=" + lvl);
            if (c > 0)
                data.setValue("Effort " + lvl, c);
        }

        if (data.getItemCount() == 0)
            return noDataChart("No effort level data");

        JFreeChart chart = ChartFactory.createPieChart("", data, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getPlot().setBackgroundPaint(Color.LIGHT_GRAY);
        return chart;
    }

    // BAR: Effort Level Distribution
    private JFreeChart effortBarChart() {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        int[] levels = {1,2,3,5,8,13};

        for (int lvl : levels) {
            int c = getCount("WHERE EffortLevel=" + lvl);
            if (c > 0)
                data.addValue(c, "Stories", String.valueOf(lvl));
        }

        if (data.getColumnCount() == 0)
            return noDataChart("No effort level data");

        JFreeChart chart = ChartFactory.createBarChart("", "Effort", "Count", data);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getPlot().setBackgroundPaint(Color.LIGHT_GRAY);
        return chart;
    }

    // CLICK LISTENER → OPEN POPUP WITH FILTERED STORIES
    private void addChartClickListener(ChartPanel panel) {

        panel.addChartMouseListener(new ChartMouseListener() {
            @Override
            public void chartMouseClicked(ChartMouseEvent e) {

                ChartEntity ent = e.getEntity();

                // PIE CLICK
                if (ent instanceof PieSectionEntity pie) {
                    handleSectionClick(pie.getSectionKey().toString());
                }

                // BAR CLICK
                if (ent instanceof CategoryItemEntity bar) {
                    handleSectionClick(bar.getColumnKey().toString());
                }
            }

            @Override
            public void chartMouseMoved(ChartMouseEvent e) {}
        });
    }


    
    // HANDLE CLICK → SHOW POPUP WINDOW
    private void handleSectionClick(String key) {

        List<UserStoryModel> stories;

        if (key.equalsIgnoreCase("Sprint Ready") ||
            key.equalsIgnoreCase("Not Ready")) {

            stories = loadStoriesByStatus(key);

        } else {
            // Effort levels
            int effort = Integer.parseInt(key.replace("Effort ", ""));
            stories = UserStoryDataAccess.listAll().stream()
                    .filter(s -> s.getEffortLevel() == effort)
                    .toList();
        }

        new FilteredStoriesWindow("Stories: " + key, stories);
    }

    // COUNT QUERY
    private int getCount(String where) {
        try (var conn = DBInitializer.connectToDb();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT COUNT(*) AS C FROM UserStories " + where)) {

            return rs.getInt("C");

        } catch (Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }
    private JFreeChart noDataChart(String msg) {
        JFreeChart chart = ChartFactory.createPieChart(msg, null, false, false, false);
        chart.setBackgroundPaint(Color.WHITE);
        return chart;
    }

    // FILTER STORIES BY STATUS
    
    private List<UserStoryModel> loadStoriesByStatus(String key) {

        boolean sprintReady = key.equalsIgnoreCase("Sprint Ready");

        return UserStoryDataAccess.listAll()
                .stream()
                .filter(s -> sprintReady ?
                        "Sprint Ready".equalsIgnoreCase(s.getStatus()) :
                        !"Sprint Ready".equalsIgnoreCase(s.getStatus()))
                .toList();
    }
}
