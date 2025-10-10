package com.zyy.view;

import com.zyy.utils.Application;
import com.zyy.utils.SystemMetric;
import com.zyy.view.renderer.Theme;
import java.util.Timer;
import java.util.TimerTask;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.StandardChartTheme;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Date;

/**
 * 系统信息监视器面板，动态实时展示系统内存和CPU的使用情况
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/6
 */
public class SystemMonitorPanel extends JPanel {

    private final TimeSeries memorySeries;
    private final TimeSeries cpuSeries;

    private final Timer timer;
    private final TitledBorder memoryBorder;
    private final TitledBorder cpuBorder;

    /**
     * 构造方法，创建此类实例对象
     */
    public SystemMonitorPanel() {
        //设置图表主题
        StandardChartTheme chartTheme = getChartTheme();
        ChartFactory.setChartTheme(chartTheme);

        //折线渲染设置
        XYLineAndShapeRenderer lineAndShapeRenderer = new XYLineAndShapeRenderer();
        lineAndShapeRenderer.setDefaultShapesVisible(false);
        lineAndShapeRenderer.setSeriesPaint(0, Theme.viewForeground);
        lineAndShapeRenderer.setSeriesStroke(0, new BasicStroke(2));

        memorySeries = new TimeSeries("memory");
        cpuSeries = new TimeSeries("cpu");
        TimeSeriesCollection memoryDataset = new TimeSeriesCollection(memorySeries);
        TimeSeriesCollection cpuDataset = new TimeSeriesCollection(cpuSeries);

        JFreeChart memoryChart = ChartFactory.createTimeSeriesChart(
                null, null, null, memoryDataset,
                false, true, false);

        JFreeChart cpuChart = ChartFactory.createTimeSeriesChart(
                null, null, null, cpuDataset,
                false, true, false);

        memoryChart.setAntiAlias(true);
        memoryChart.setTextAntiAlias(true);
        XYPlot memoryPlot = memoryChart.getXYPlot();
        memoryPlot.setRenderer(lineAndShapeRenderer);
        memoryPlot.setOutlineVisible(false);
        memoryPlot.setRangeGridlinesVisible(false);
        memoryPlot.setDomainGridlinesVisible(false);
        NumberAxis memoryYAxis = (NumberAxis) memoryPlot.getRangeAxis();
        memoryYAxis.setRange(0, SystemMetric.TOTAL_MEMORY);
        memoryYAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        memoryYAxis.setAxisLinePaint(Theme.viewForeground);
        memoryYAxis.setAxisLineStroke(new BasicStroke(1));
        memoryYAxis.setTickMarkPaint(Theme.viewForeground);
        memoryYAxis.setTickMarkStroke(new BasicStroke(1));
        ValueAxis memoryXAxis = memoryPlot.getDomainAxis();
        memoryXAxis.setAxisLinePaint(Theme.viewForeground);
        memoryXAxis.setAxisLineStroke(new BasicStroke(1));
        memoryXAxis.setTickMarkPaint(Theme.viewForeground);
        memoryXAxis.setTickMarkStroke(new BasicStroke(1));

        cpuChart.setAntiAlias(true);
        cpuChart.setTextAntiAlias(true);
        cpuChart.setBorderPaint(Theme.viewForeground);
        XYPlot cpuPlot = cpuChart.getXYPlot();
        cpuPlot.setRenderer(lineAndShapeRenderer);
        cpuPlot.setOutlineVisible(false);
        cpuPlot.setRangeGridlinesVisible(false);
        cpuPlot.setDomainGridlinesVisible(false);
        NumberAxis cpuYAxis = (NumberAxis) cpuPlot.getRangeAxis();
        cpuYAxis.setRange(0, 100);
        cpuYAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        cpuYAxis.setAxisLinePaint(Theme.viewForeground);
        cpuYAxis.setAxisLineStroke(new BasicStroke(1));
        cpuYAxis.setTickMarkPaint(Theme.viewForeground);
        cpuYAxis.setTickMarkStroke(new BasicStroke(1));
        ValueAxis cpuXAxis = cpuPlot.getDomainAxis();
        cpuXAxis.setAxisLinePaint(Theme.viewForeground);
        cpuXAxis.setAxisLineStroke(new BasicStroke(1));
        cpuXAxis.setTickMarkPaint(Theme.viewForeground);
        cpuXAxis.setTickMarkStroke(new BasicStroke(1));

        ChartPanel memoryPanel = new ChartPanel(memoryChart);
        memoryBorder = new TitledBorder(Application.getString("systemMonitor.memory.tip"));
        memoryPanel.setBorder(memoryBorder);

        ChartPanel cpuPanel = new ChartPanel(cpuChart);
        cpuBorder = new TitledBorder(Application.getString("systemMonitor.cpu.tip"));
        cpuPanel.setBorder(cpuBorder);

        this.setLayout(new GridLayout(2, 1));
        this.add(memoryPanel);
        this.add(cpuPanel);

        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                addMemoryInfo(0, SystemMetric.getUsedMemory());
                addCPUInfo(0, SystemMetric.getCPUPercent());
            }
        }, 1500, 1500);
    }

    private StandardChartTheme getChartTheme() {
        Font themeLargeFont = new Font(Application.GLOBAL_FONT_NAME, Font.PLAIN, 14);
        Font themeNormalFont = new Font(Application.GLOBAL_FONT_NAME, Font.PLAIN, 12);
        Font themeSmallFont = new Font(Application.GLOBAL_FONT_NAME, Font.PLAIN, 8);
        StandardChartTheme chartTheme = new StandardChartTheme("theme");
        chartTheme.setLargeFont(themeLargeFont);
        chartTheme.setRegularFont(themeNormalFont);
        chartTheme.setSmallFont(themeSmallFont);
        chartTheme.setExtraLargeFont(themeLargeFont);
        chartTheme.setTickLabelPaint(Theme.viewForeground);
        chartTheme.setBaselinePaint(Theme.viewForeground);
        chartTheme.setChartBackgroundPaint(Theme.viewBackground);
        chartTheme.setPlotBackgroundPaint(Theme.viewBackground);
        return chartTheme;
    }

    /**
     * 添加实时内存信息
     *
     * @param second second int
     * @param size   used memory size float
     */
    public void addMemoryInfo(int second, float size) {
        if (this.isValid()) {
            this.memorySeries.addOrUpdate(new Second(new Date()), size);
        }
    }

    /**
     * 添加实时cpu使用率信息
     *
     * @param second  second int
     * @param percent cpu percent float
     */
    public void addCPUInfo(int second, float percent) {
        if (this.isValid()) {
            this.cpuSeries.addOrUpdate(new Second(new Date()), percent);
        }
    }

    public void disposePanel() {
        if (timer != null) {
            timer.cancel();
        }
    }

    /**
     * 更新UI界面的语言文本
     */
    public void updateUILanguage() {
        memoryBorder.setTitle(Application.getString("systemMonitor.memory.tip"));
        cpuBorder.setTitle(Application.getString("systemMonitor.cpu.tip"));
    }
}
