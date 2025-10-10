package com.zyy.view;

import com.zyy.base.SeqFormat;
import com.zyy.base.SeqIOTools;
import com.zyy.utils.Application;
import com.zyy.view.flow.ModuleListPanel;
import com.zyy.view.genome.GeneTablePanel;
import com.zyy.view.genome.ContigInfoPanel;
import com.zyy.view.genome.SequencePanel;
import com.zyy.view.renderer.ZyyBioTheme;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.Timer;

/**
 * 用于测试各个功能面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/1
 */
public class FrameTest extends JFrame {

    GeneTablePanel geneTablePane;
    SequencePanel sequencePanel;
    ConsolePanel consolePanel;
    ResultFileSetPanel resultFileSetPanel;
    SystemMonitorPanel monitorPanel;
    WorkSpacePanel workSpacePanel;
    ModuleListPanel moduleListPanel;
    ContigInfoPanel contigInfoPanel;

    Timer timer;

    public FrameTest() {
        initWindow();
        initMenuBar();

//        testGenePanel();
//        testConsolePanel();
//        testMonitorPanel();
//        testSequencePanel();
//        testResultFileSetPanel();
//        testWorkSpacePanel();
//        testModuleListPanel();
        testGenomeInfoPanel();

        this.setVisible(true);


    }

    public static void main(String[] args) {
        ZyyBioTheme.setup();
        ZyyBioTheme.installLafInfo();

        Application.initSystemComponent();
        Application.initSystemConfig();

        FrameTest frame = new FrameTest();
        frame.setSize(frame.getWidth() + 20, frame.getHeight());
    }

    private void testModuleListPanel() {
        moduleListPanel = new ModuleListPanel();
        getContentPane().add(moduleListPanel);
    }

    private void testWorkSpacePanel(){
        Application.initSystemConfig();
//        WorkFlowManager.getInstance().runWorkFlow(null);
        workSpacePanel = new WorkSpacePanel();
        getContentPane().add(workSpacePanel);
    }

    private void testGenomeInfoPanel(){
        contigInfoPanel = new ContigInfoPanel();
        contigInfoPanel.setSequence(SeqIOTools.getDNASequence(new File("E:\\诺安百特工作\\数据\\噬菌体序列\\分析\\annotation\\gbk\\ASP11.fasta.genbank"), SeqFormat.GENBANK));
        getContentPane().add(contigInfoPanel);
    }

    private void testGenePanel() {
        geneTablePane = new GeneTablePanel();
        this.getContentPane().add(geneTablePane);
    }

    private void testSequencePanel() {
        sequencePanel = new SequencePanel();
        sequencePanel.setSequence("GTCGAATCCTAGAAGCCTACCAAATTGAAATGGACTACGGCACCAAGCTTGGTATCTACC" +
                "AAGGCAAAATTAAACTAGATGCTAACGAAAAAGTGGAAGCTGATGTCCTTTACTTGGGCC" +
                "GTGTATCTTTGGTTGCGCGTAGCCTGTCTGGTGACAAATTCTGGAGTTGGTCGCAACAGC" +
                "AACAAGCCTGGCAGCCTGTTGGTTCGGAACAAAAGACCGAGCTAGATAAGGCGTTTGCTA" +
                "TGGCAAACAAACAAATTGCACCGAGTATGTTAACTCTGCCAGTGTCACTAACGGTTGCGG" +
                "AGGGCAAGTAAATGATCAAGAAATGGCTATCGGTTGCTCTTATCTCAACCGCGGCGATGA" +
                "TGCCTCACACGACGTTCGCGAGTGATACGTTGTTGCAAAAAGCGCAGCAAGAAAATCGTC" +
                "AGCAGCAAACGCACAATGCGTCACGTGAATCGGGTTTCAAGAAAACCGAACAAGAGCTGC" +
                "AAGCAATTAAAAACAAGCTTGTTGCTGAGCGTGCAGCCCTTCAAGCCGAAGCTGATACAT" +
                "TAAGCGTCACGTTTAGTGAAAATGAAGCGGAACTGGCTCAGCTAGAAGAAAAATTGCGTT" +
                "TAGAAACGGGCAGCCTAGGCGAACTATTTGGTGTTGTTCGTCAAAACGCGAAAGAGCTTG" +
                "AGTCAGAACTGAAACACGCAGTGACAGGCGTAGATGCCAACTCATATCAAAAAGACATTG" +
                "AAGCTATTGTCGCGGCGAAGTCTCTACCGACGTTGAAGCAGTTGCAAGCGATGTGGCGCA" +
                "GTATGGAAGAGCAAGTTACCGCAAGTGGCGAACTGGCGAAGGTCTCTTTCACTTTGCTCG" +
                "ATGGAGAAGGTAAAGAACAGACAGTCAATGGTGTTCGTCTTGGCGCAATGGCACTACTTG" +
                "ATGACAATGGCTATGTGAAATGGAACGGCCAGCGTGGTGACGCAGTGAACTATTTGCGTC" +
                "AGCCAGAAAATGGTCCGACAGCGAGCGCATTCACCAACGGCGAATTGGATTCGTTAGTTA" +
                "TTGACCCATCGCGTGGCATTCTTTTAGAACAGCTAGCGAACTCGCCAACGCTGGAAGATC" +
                "GTCTAAATGCGGGGGGCGTAGTTGGTCAGATCATCCTTGTTCTATTGGCGATTGGTTTGA" +
                "TTATCGCGTTGGTTCGCGGTGTGTCTCTTTTCATTGCTCGCCAAAAAATCGCGAAGCAGC" +
                "TAAAGAATCCAACCAAAGCAGAAGATAACCCTCTAGGTCGCGTTCTTTCTGTTTATCAAA" +
                "ACGACAAACATCGAAGTGTCGAAGCATTAGAATTGCGTCTACTTGAGGCGGTGGTTGATG" +
                "AGCAAACGCACCTTGAAAAAGGCCTATCGATGCTGAAACTGCTTGCAGCGCTGGCACCAA" +
                "TGTTAGGTCTGCTAGGTACGGTAACGGGCATGATCGAAACATTCCAAGTGATCACTCAGT" +
                "TTGGTAATGGCGATCCAAAAGTCATGGCGGGCGGTATTTCGATGGCGTTGGTGACAACGG" +
                "TTCTCGGCTTGGTAGCCGCAATGCCACTGCTTCTGGCGCATAATGTGCTGAGTTCTCAAG" +
                "CCGAGAGCATTCGCAACATTCTAGAAAAGCAGGGTATTGGCTTAGTTGCTGAACAAGCAG" +
                "AGCGCGATATGTCTAACAACAAAGGCAACCGTAACACGATAGCGGAGAACGCAGCGTAAT" +
                "GGAGCAGATCCTACTCAACACTTTGGGTTTGATCAGTGAGGATTGGGCCAATACCTTGAT" +
                "GAGCTTTATGCAGCAAGGTGGCCAAATCCTATGGTGGTTGGCAGCCGTTGTAGCGGTGTG" +
                "TTGGTTACTGGTTATGGAGCGAGTGGTTTACTTAACGACGGTATTTCCGAAGGTAAACAA", true);
        this.getContentPane().add(sequencePanel);
    }

    private void testResultFileSetPanel() {
        resultFileSetPanel = new ResultFileSetPanel();


        String[] files = new String[]{
                "C:\\Users\\PC\\Desktop\\新建文件夹\\1A.fasta",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\erwotgiwerohg.fq",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\sfajgsag.gbk",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\zdcsfgoweri照给我.fq.gz",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\合唱不是.gff",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\新建文本文档.txt",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\总是一个文件.svg",
                "C:\\Users\\PC\\Desktop\\新建文件夹\\youshiai.ppt"};
        List<String> fileList = new ArrayList<>(Arrays.asList(files));
        resultFileSetPanel.addResultList("firstTargetFile", fileList);
        this.getContentPane().add(resultFileSetPanel);
    }

    private void testMonitorPanel() {
        monitorPanel = new SystemMonitorPanel();
        this.getContentPane().add(monitorPanel);
    }

    private void testConsolePanel() {
        consolePanel = new ConsolePanel();
        getContentPane().add(consolePanel);
        timer = new Timer(500, (e) -> {
            System.err.println("ldsgjldgjewrlgjwerljgelrjlerjhlj");
        });
        timer.start();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("文件");
        JMenuItem openMenuItem = new JMenuItem("打开");
        fileMenu.add(openMenuItem);
        menuBar.add(fileMenu);
        this.setJMenuBar(menuBar);
    }

    private void initWindow() {
        Dimension dimension = new Dimension(800, 600);
        this.setSize(dimension);
        this.setMinimumSize(dimension);
        this.setLocationRelativeTo(null);
        this.setTitle("生信分析平台");
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }

    @Override
    public void dispose() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        if (consolePanel != null) {
            consolePanel.disposePanel();
        }
        if (workSpacePanel != null) {
            workSpacePanel.disposePanel();
        }
        super.dispose();

    }
}
