package com.hrproject.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.plot.PiePlot;

import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;

public class ChartFrame extends JFrame {

    public ChartFrame() {
        setTitle("Employee Analytics");
        setSize(1000, 600);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(1, 2)); // 2 charts side by side

        // ================= PIE CHART =================
        DefaultPieDataset dataset = new DefaultPieDataset();

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//"
            );

            String sql = "SELECT status, COUNT(*) as total FROM employee GROUP BY status";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                dataset.setValue(rs.getString("status"), rs.getInt("total"));
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        JFreeChart pieChart = ChartFactory.createPieChart(
            "Employee Status",
            dataset,
            true,
            true,
            false
        );

        PiePlot plot = (PiePlot) pieChart.getPlot();
        plot.setSectionPaint("Active", Color.GREEN);
        plot.setSectionPaint("On Leave", Color.ORANGE);
        plot.setSectionPaint("Inactive", Color.RED);

        ChartPanel pieChartPanel = new ChartPanel(pieChart);

        // ================= BAR CHART =================
        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//"
            );

            String sql = "SELECT department, COUNT(*) as total FROM employee GROUP BY department";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                barDataset.setValue(
                    rs.getInt("total"),
                    "Employees",
                    rs.getString("department")
                );
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        JFreeChart barChart = ChartFactory.createBarChart(
            "Employees per Department",
            "Department",
            "Number of Employees",
            barDataset
        );
        
        CategoryPlot plotBar = barChart.getCategoryPlot();
BarRenderer renderer = (BarRenderer) plotBar.getRenderer();
renderer.setSeriesPaint(0, Color.GREEN);

        ChartPanel barChartPanel = new ChartPanel(barChart);

        // ================= ADD TO FRAME =================
        add(pieChartPanel);
        add(barChartPanel);
    }
}