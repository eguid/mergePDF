package cc.eguid.tools.ui;

import cc.eguid.tools.log.AppLogger;
import cc.eguid.tools.utils.Utils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.PDFMergerUtility;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF转换合并工具主界面
 */
public class PDFToolUI extends JFrame {
    // UI组件
    private JButton btnImport, btnClear;
    private JList<String> pdfList;
    private DefaultListModel<String> listModel;

    // 标签页组件
    private JTabbedPane tabbedPane;

    // 合并PDF标签页组件
    private JPanel mergeTab;
    private JButton btnPreviewMerge, btnExportFast, btnExportHighQuality;
    private JPanel mergePreviewPanel;

    // 转换为图片标签页组件
    private JPanel imageTab;
    private JButton btnPreviewLongImage, btnExportImages;
    private JComboBox<String> imageExportMode;
    private JSpinner dpiSpinner;
    private JPanel imagePreviewPanel;

    // 预览区域滚动条
    private JScrollPane mergePreviewScroll, imagePreviewScroll;

    // 数据存储
    private List<File> pdfFiles;

    // Unicode图标-Unicode字符使用转义序列
    private static final String ICON_IMPORT = "\u2191 ";    // 上传箭头 ↑
    private static final String ICON_CLEAR = "\u2716 ";     // 粗乘号 ✖
    private static final String ICON_PREVIEW = "\uD83D\uDC41 ";  // 眼睛 👁️
    private static final String ICON_MERGE = "\uD83D\uDD04 ";    // 顺时针箭头 🔄
    private static final String ICON_EXPORT = "\uD83D\uDCBE ";   // 软盘 💾
    private static final String ICON_IMAGE = "\uD83D\uDDBC ";    // 画框 🖼️
    private static final String ICON_LONG_IMAGE = "\uD83D\uDCCF "; // 直尺 📏
    private static final String ICON_PDF = "\uD83D\uDCC4 ";      // 页面 📄
    private static final String ICON_FAST = "\u26A1 ";     // 闪电 ⚡
    private static final String ICON_QUALITY = "\u2605 ";   // 黑色五角星 ★
    private static final String ICON_SETTINGS = "\u2699 ";  // 齿轮 ⚙️
    private static final String ICON_SUCCESS = "\u2714 ";   // 勾号 ✔
    private static final String ICON_ERROR = "\u2718 ";     // 十字 ✘
    private static final String ICON_WARNING = "\u26A0 ";   // 警告 ⚠️
    private static final String ICON_LOADING = "\u23F3 ";  // 沙漏 ⏳


    ExtMenuModule extMenuModule=new ExtMenuModule();

    //logo配置
    private static final String LOGO_RESOURCE = "/logo.png";

    public PDFToolUI(String title) {
        super(title);
        initComponents();
        setupLayout();
        setupListeners();

        pdfFiles = new ArrayList<>();

        if(setWindowIcon()){
            AppLogger.debug("窗口图标加载成功");
        }else{
            AppLogger.debug("窗口图标加载失败");
        }
        setJMenuBar(extMenuModule.createMenuBar());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 550);
        setLocationRelativeTo(null);

        setVisible(true);
    }


    // 替换原来的setWindowIcon方法
    private boolean setWindowIcon() {
        // 优先尝试从资源加载
        ImageIcon icon= Utils.loadIconFromResource(LOGO_RESOURCE);
        if (icon != null) {
            setIconImage(icon.getImage());
            return true;
            // 尝试从外部文件加载
        }else return loadIconFromFile(LOGO_RESOURCE);
    }

    // 从文件系统加载图标
    private boolean loadIconFromFile(String filePath) {
        try {
            File iconFile = new File(filePath);
            if (iconFile.exists()) {
                ImageIcon icon = new ImageIcon(filePath);
                setIconImage(icon.getImage());
                return true;
            }
        } catch (Exception e) {
            AppLogger.error("加载图标文件失败: " + filePath, e);
        }
        return false;
    }

    private void initComponents() {
        // 左侧面板组件
        btnImport = new JButton(ICON_IMPORT + "导入PDF");
        btnClear = new JButton(ICON_CLEAR + "清空列表");

        // PDF文件列表
        listModel = new DefaultListModel<>();
        pdfList = new JList<>(listModel);
        pdfList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // 创建标签页容器
        tabbedPane = new JTabbedPane();

        // ========== 合并PDF标签页 ==========
        mergeTab = new JPanel(new BorderLayout(10, 10));
        mergeTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 合并PDF按钮面板
        JPanel mergeButtonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        btnPreviewMerge = new JButton(ICON_PREVIEW + " 预览合并效果");
        btnExportFast = new JButton(ICON_FAST + " 快速导出PDF");
        btnExportHighQuality = new JButton(ICON_QUALITY + " 高质量导出PDF");

        mergeButtonPanel.add(btnPreviewMerge);
        mergeButtonPanel.add(btnExportFast);
        mergeButtonPanel.add(btnExportHighQuality);

        JPanel mergeButtonContainer = new JPanel(new BorderLayout());
        mergeButtonContainer.setBorder(new TitledBorder(ICON_MERGE + "合并操作"));
        mergeButtonContainer.add(mergeButtonPanel, BorderLayout.NORTH);

        // 合并预览区域
        mergePreviewPanel = new JPanel(new BorderLayout());
        mergePreviewPanel.add(new JLabel("👀点击左侧PDF文件预览单个页面", SwingConstants.CENTER), BorderLayout.CENTER);
        mergePreviewScroll = new JScrollPane(mergePreviewPanel);
        mergePreviewScroll.setPreferredSize(new Dimension(700, 600));

        JPanel mergePreviewContainer = new JPanel(new BorderLayout());
        mergePreviewContainer.setBorder(new TitledBorder(ICON_PREVIEW + " 预览区域"));
        mergePreviewContainer.add(mergePreviewScroll, BorderLayout.CENTER);

        // 布局合并PDF标签页
        mergeTab.add(mergeButtonContainer, BorderLayout.WEST);
        mergeTab.add(mergePreviewContainer, BorderLayout.CENTER);

        // ========== 转换为图片标签页 ==========
        imageTab = new JPanel(new BorderLayout(10, 10));
        imageTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 图片转换按钮面板 - 修改布局
        JPanel imageButtonPanel = new JPanel();
        imageButtonPanel.setLayout(new BoxLayout(imageButtonPanel, BoxLayout.Y_AXIS));

        btnPreviewLongImage = new JButton(ICON_LONG_IMAGE + "预览整张长图");
        btnExportImages = new JButton(ICON_EXPORT + "导出为图片");

        // 图片转换按钮面板
//        JPanel imageButtonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
//        btnPreviewLongImage = new JButton(ICON_LONG_IMAGE + "预览整张长图");
//        btnExportImages = new JButton(ICON_EXPORT + "导出为图片");

        // 图片导出选项
        JPanel imageOptionsPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        imageOptionsPanel.setBorder(new TitledBorder(ICON_SETTINGS + "导出选项"));
        imageExportMode = new JComboBox<>(new String[]{ICON_IMAGE + "每页一张图", ICON_LONG_IMAGE + "整张长图"});
        dpiSpinner = new JSpinner(new SpinnerNumberModel(150, 72, 300, 10));

        imageOptionsPanel.add(new JLabel("导出模式:"));
        imageOptionsPanel.add(imageExportMode);
        imageOptionsPanel.add(new JLabel("DPI:"));
        imageOptionsPanel.add(dpiSpinner);

        imageButtonPanel.add(btnPreviewLongImage);
        imageButtonPanel.add(imageOptionsPanel);
        imageButtonPanel.add(new JPanel()); // 空白占位
        imageButtonPanel.add(btnExportImages);

        JPanel imageButtonContainer = new JPanel(new BorderLayout());
        imageButtonContainer.setBorder(new TitledBorder(ICON_IMAGE + "图片操作"));
        imageButtonContainer.add(imageButtonPanel, BorderLayout.NORTH);

        // 图片预览区域
        imagePreviewPanel = new JPanel(new BorderLayout());
        imagePreviewPanel.add(new JLabel("👀 点击左侧PDF文件预览单个页面", SwingConstants.CENTER), BorderLayout.CENTER);
        imagePreviewScroll = new JScrollPane(imagePreviewPanel);
        imagePreviewScroll.setPreferredSize(new Dimension(700, 600));

        JPanel imagePreviewContainer = new JPanel(new BorderLayout());
        imagePreviewContainer.setBorder(new TitledBorder(ICON_PREVIEW + "预览区域"));
        imagePreviewContainer.add(imagePreviewScroll, BorderLayout.CENTER);

        // 布局转换为图片标签页
        imageTab.add(imageButtonContainer, BorderLayout.WEST);
        imageTab.add(imagePreviewContainer, BorderLayout.CENTER);

        // 添加标签页
        tabbedPane.addTab(ICON_PDF + "多个PDF合并", mergeTab);
        tabbedPane.addTab(ICON_IMAGE + "PDF转换为图片", imageTab);
    }

    private void setupLayout() {
        // 左侧控制面板
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        buttonPanel.add(btnImport);
        buttonPanel.add(btnClear);

        JPanel buttonContainer = new JPanel(new BorderLayout());
        buttonContainer.setBorder(new TitledBorder(ICON_SETTINGS + "文件操作"));
        buttonContainer.add(buttonPanel, BorderLayout.NORTH);

        // 列表面板
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(new TitledBorder(ICON_PDF + "PDF文件列表"));
        listPanel.add(new JScrollPane(pdfList), BorderLayout.CENTER);

        leftPanel.add(buttonContainer, BorderLayout.NORTH);
        leftPanel.add(listPanel, BorderLayout.CENTER);

        // 主布局
        setLayout(new BorderLayout(10, 10));
        add(leftPanel, BorderLayout.WEST);
        add(tabbedPane, BorderLayout.CENTER);

        // 设置面板大小
        leftPanel.setPreferredSize(new Dimension(300, 0));

    }


    private void setupListeners() {
        btnImport.addActionListener(e -> importPDFs());
        btnClear.addActionListener(e -> clearList());

        // 合并PDF标签页按钮事件
        btnPreviewMerge.addActionListener(e -> previewMergedPDF());
        btnExportFast.addActionListener(e -> exportAsPDF(false)); // 快速模式
        btnExportHighQuality.addActionListener(e -> exportAsPDF(true)); // 高质量模式

        // 转换为图片标签页按钮事件
        btnPreviewLongImage.addActionListener(e -> previewLongImage());
        btnExportImages.addActionListener(e -> exportAsImages());

        pdfList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                // 根据当前标签页更新预览
                if (tabbedPane.getSelectedIndex() == 0) {
                    // 合并PDF标签页
                    if (pdfList.getSelectedIndex() >= 0) {
                        previewSelectedPDF();
                    }
                } else {
                    // 转换为图片标签页
                    if (pdfList.getSelectedIndex() >= 0) {
                        previewSelectedImage();
                    }
                }
            }
        });

        // 标签页切换事件
        tabbedPane.addChangeListener(e -> {
            if (pdfList.getSelectedIndex() >= 0) {
                if (tabbedPane.getSelectedIndex() == 0) {
                    previewSelectedPDF();
                } else {
                    previewSelectedImage();
                }
            }
        });
    }

    private void importPDFs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter("📄 PDF文件", "pdf"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            for (File file : files) {
                if (!pdfFiles.contains(file)) {
                    try {
                        PDDocument doc = Loader.loadPDF(file);
                        int pageCount = doc.getNumberOfPages();
                        pdfFiles.add(file);
                        listModel.addElement("📄 " + file.getName() + " (" + pageCount + "页)");
                        doc.close();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "❌ 无法加载文件: " + file.getName(), "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
            if (!pdfFiles.isEmpty()) {
                pdfList.setSelectedIndex(0);
            }
        }
    }

    private void previewSelectedPDF() {
        int index = pdfList.getSelectedIndex();
        if (index >= 0 && index < pdfFiles.size()) {
            File pdfFile = pdfFiles.get(index);
            showPDFPreview(pdfFile, mergePreviewPanel, mergePreviewScroll);
        }
    }

    private void previewSelectedImage() {
        int index = pdfList.getSelectedIndex();
        if (index >= 0 && index < pdfFiles.size()) {
            File pdfFile = pdfFiles.get(index);
            showImagePreview(pdfFile, imagePreviewPanel, imagePreviewScroll);
        }
    }

    private void showPDFPreview(File pdfFile, JPanel previewPanel, JScrollPane scrollPane) {
        try {
            PDDocument doc = Loader.loadPDF(pdfFile);
            PDFRenderer renderer = new PDFRenderer(doc);

            if (doc.getNumberOfPages() == 0) {
                doc.close();
                previewPanel.removeAll();
                previewPanel.add(new JLabel("⚠️ PDF文件没有页面", SwingConstants.CENTER), BorderLayout.CENTER);
                previewPanel.revalidate();
                previewPanel.repaint();
                return;
            }

            BufferedImage pageImage = renderer.renderImageWithDPI(0, 96, ImageType.RGB);

            int renderedWidth = pageImage.getWidth();
            int renderedHeight = pageImage.getHeight();
            float renderedRatio = (float) renderedWidth / renderedHeight;

            int previewWidth, previewHeight;
            int maxPreviewWidth = 600;

            if (renderedRatio > 1) {
                previewWidth = Math.min(maxPreviewWidth, renderedWidth);
                previewHeight = (int) (previewWidth / renderedRatio);
            } else {
                previewHeight = Math.min(800, renderedHeight);
                previewWidth = (int) (previewHeight * renderedRatio);
            }

            previewWidth = Math.max(100, previewWidth);
            previewHeight = Math.max(100, previewHeight);

            Image scaledImage = pageImage.getScaledInstance(previewWidth, previewHeight, Image.SCALE_SMOOTH);
            BufferedImage previewImage = new BufferedImage(previewWidth, previewHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = previewImage.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, previewWidth, previewHeight, null);
            g2d.dispose();

            doc.close();

            previewPanel.removeAll();
            JLabel imageLabel = new JLabel(new ImageIcon(previewImage));
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            previewPanel.add(imageLabel, BorderLayout.CENTER);
            previewPanel.revalidate();
            previewPanel.repaint();

        } catch (IOException ex) {
            ex.printStackTrace();
            previewPanel.removeAll();
            previewPanel.add(new JLabel("❌ 预览失败: " + ex.getMessage(), SwingConstants.CENTER), BorderLayout.CENTER);
            previewPanel.revalidate();
            previewPanel.repaint();
        }
    }

    /**
     * 显示图片预览
     * @param pdfFile
     * @param previewPanel
     * @param scrollPane
     */
    private void showImagePreview(File pdfFile, JPanel previewPanel, JScrollPane scrollPane) {
        try {
            PDDocument doc = Loader.loadPDF(pdfFile);
            PDFRenderer renderer = new PDFRenderer(doc);

            if (doc.getNumberOfPages() == 0) {
                doc.close();
                previewPanel.removeAll();
                previewPanel.add(new JLabel("⚠️ PDF文件没有页面", SwingConstants.CENTER), BorderLayout.CENTER);
                previewPanel.revalidate();
                previewPanel.repaint();
                return;
            }

            // 渲染第一页
            BufferedImage pageImage = renderer.renderImageWithDPI(0, 96, ImageType.RGB);

            int renderedWidth = pageImage.getWidth();
            int renderedHeight = pageImage.getHeight();
            float renderedRatio = (float) renderedWidth / renderedHeight;

            int previewWidth, previewHeight;
            int maxPreviewWidth = 600;

            if (renderedRatio > 1) {
                previewWidth = Math.min(maxPreviewWidth, renderedWidth);
                previewHeight = (int) (previewWidth / renderedRatio);
            } else {
                previewHeight = Math.min(800, renderedHeight);
                previewWidth = (int) (previewHeight * renderedRatio);
            }

            previewWidth = Math.max(100, previewWidth);
            previewHeight = Math.max(100, previewHeight);

            Image scaledImage = pageImage.getScaledInstance(previewWidth, previewHeight, Image.SCALE_SMOOTH);
            BufferedImage previewImage = new BufferedImage(previewWidth, previewHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = previewImage.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, previewWidth, previewHeight, null);
            g2d.dispose();

            doc.close();

            previewPanel.removeAll();
            JLabel imageLabel = new JLabel(new ImageIcon(previewImage));
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            previewPanel.add(imageLabel, BorderLayout.CENTER);
            previewPanel.revalidate();
            previewPanel.repaint();

        } catch (IOException ex) {
            ex.printStackTrace();
            previewPanel.removeAll();
            previewPanel.add(new JLabel("❌ 预览失败: " + ex.getMessage(), SwingConstants.CENTER), BorderLayout.CENTER);
            previewPanel.revalidate();
            previewPanel.repaint();
        }
    }

    /**
     * 预览合并后pdf
     */
    private void previewMergedPDF() {
        if (pdfFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ 请先导入PDF文件", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            mergePreviewPanel.removeAll();
            JPanel pagesPanel = new JPanel();
            pagesPanel.setLayout(new BoxLayout(pagesPanel, BoxLayout.Y_AXIS));

            int pageCounter = 1;
            for (int fileIndex = 0; fileIndex < pdfFiles.size(); fileIndex++) {
                File file = pdfFiles.get(fileIndex);
                try (PDDocument doc = Loader.loadPDF(file)) {
                    PDFRenderer renderer = new PDFRenderer(doc);

                    JLabel titleLabel = new JLabel("📄 文件 " + (fileIndex + 1) + ": " + file.getName());
                    titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                    pagesPanel.add(titleLabel);

                    for (int pageNum = 0; pageNum < doc.getNumberOfPages(); pageNum++) {
                        BufferedImage pageImage = renderer.renderImageWithDPI(pageNum, 72, ImageType.RGB);

                        int renderedWidth = pageImage.getWidth();
                        int renderedHeight = pageImage.getHeight();
                        float renderedRatio = (float) renderedWidth / renderedHeight;

                        int previewWidth, previewHeight;
                        int maxPreviewWidth = 500;

                        if (renderedRatio > 1) {
                            previewWidth = Math.min(maxPreviewWidth, renderedWidth);
                            previewHeight = (int) (previewWidth / renderedRatio);
                        } else {
                            previewHeight = (int) (maxPreviewWidth / renderedRatio);
                            previewWidth = maxPreviewWidth;
                        }

                        previewWidth = Math.max(100, previewWidth);
                        previewHeight = Math.max(100, previewHeight);

                        Image scaledImage = pageImage.getScaledInstance(previewWidth, previewHeight, Image.SCALE_SMOOTH);
                        BufferedImage previewImage = new BufferedImage(previewWidth, previewHeight, BufferedImage.TYPE_INT_RGB);
                        Graphics2D g2d = previewImage.createGraphics();
                        g2d.drawImage(scaledImage, 0, 0, previewWidth, previewHeight, null);
                        g2d.dispose();

                        JLabel imageLabel = new JLabel(new ImageIcon(previewImage));
                        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

                        JPanel pageWrapper = new JPanel(new BorderLayout());
                        pageWrapper.setBorder(BorderFactory.createTitledBorder("📄 第 " + pageCounter + " 页"));
                        pageWrapper.add(imageLabel, BorderLayout.CENTER);

                        pagesPanel.add(pageWrapper);
                        pagesPanel.add(Box.createVerticalStrut(10));

                        pageCounter++;
                    }

                    if (fileIndex < pdfFiles.size() - 1) {
                        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
                        pagesPanel.add(separator);
                        pagesPanel.add(Box.createVerticalStrut(10));
                    }

                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }

            mergePreviewPanel.add(new JScrollPane(pagesPanel), BorderLayout.CENTER);
            mergePreviewPanel.revalidate();
            mergePreviewPanel.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * 预览长图
     */
    private void previewLongImage() {
        if (pdfFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this, ICON_WARNING+" 请先导入PDF文件", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 创建进度对话框
        JDialog progressDialog = new JDialog(this,  ICON_LOADING+" 正在生成预览...", false);
        progressDialog.setLayout(new BorderLayout());

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);

        JButton cancelButton = new JButton(ICON_ERROR+" 取消");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(cancelButton);

        progressDialog.add(new JLabel(ICON_LOADING+ "正在生成长图预览，请稍候...", SwingConstants.CENTER), BorderLayout.NORTH);
        progressDialog.add(progressBar, BorderLayout.CENTER);
        progressDialog.add(buttonPanel, BorderLayout.SOUTH);
        progressDialog.setSize(400, 150);
        progressDialog.setLocationRelativeTo(this);

        btnPreviewLongImage.setEnabled(false);

        Thread previewThread = new Thread(() -> {
            try {
                // 使用较低的DPI预览（72 DPI）
                int previewDpi = 72;
                List<BufferedImage> allPageImages = new ArrayList<>();
                int maxWidth = 0;
                int totalHeight = 0;

                int totalPages = 0;
                for (File pdfFile : pdfFiles) {
                    try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                        totalPages += doc.getNumberOfPages();
                    }
                }

                int processedPages = 0;
                for (File pdfFile : pdfFiles) {
                    try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                        PDFRenderer renderer = new PDFRenderer(doc);

                        for (int page = 0; page < doc.getNumberOfPages(); page++) {
                            BufferedImage pageImage = renderer.renderImageWithDPI(page, previewDpi, ImageType.RGB);
                            allPageImages.add(pageImage);
                            maxWidth = Math.max(maxWidth, pageImage.getWidth());
                            totalHeight += pageImage.getHeight();

                            processedPages++;
                            final int progress = (int) ((processedPages / (float) totalPages) * 100);
                            int finalTotalPages = totalPages;
                            int finalProcessedPages = processedPages;
                            SwingUtilities.invokeLater(() -> {
                                progressBar.setValue(progress);
                                progressBar.setString("🔄 正在渲染 " + finalProcessedPages + "/" + finalTotalPages + " 页");
                            });

                            if (Thread.currentThread().isInterrupted()) {
                                throw new IOException("预览被用户取消");
                            }
                        }
                    }
                }

                // 创建长图预览（缩小显示）
                BufferedImage longImage = new BufferedImage(maxWidth, totalHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = longImage.createGraphics();

                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, maxWidth, totalHeight);

                int currentY = 0;
                for (BufferedImage pageImage : allPageImages) {
                    int x = (maxWidth - pageImage.getWidth()) / 2;
                    g2d.drawImage(pageImage, x, currentY, null);
                    currentY += pageImage.getHeight();
                }

                g2d.dispose();

                // 计算预览尺寸（缩小显示）
                int previewWidth = Math.min(600, maxWidth);
                int previewHeight = (int) ((previewWidth / (float) maxWidth) * totalHeight);

                Image scaledImage = longImage.getScaledInstance(previewWidth, previewHeight, Image.SCALE_SMOOTH);
                BufferedImage previewImage = new BufferedImage(previewWidth, previewHeight, BufferedImage.TYPE_INT_RGB);
                g2d = previewImage.createGraphics();
                g2d.drawImage(scaledImage, 0, 0, previewWidth, previewHeight, null);
                g2d.dispose();

                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    btnPreviewLongImage.setEnabled(true);

                    imagePreviewPanel.removeAll();
                    JLabel imageLabel = new JLabel(new ImageIcon(previewImage));
                    imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    imagePreviewPanel.add(imageLabel, BorderLayout.CENTER);
                    imagePreviewPanel.revalidate();
                    imagePreviewPanel.repaint();
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    btnPreviewLongImage.setEnabled(true);
                    JOptionPane.showMessageDialog(PDFToolUI.this,
                        "❌ 预览失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                });
            }
        });

        cancelButton.addActionListener(e -> {
            previewThread.interrupt();
            progressDialog.dispose();
            btnPreviewLongImage.setEnabled(true);
        });

        progressDialog.setVisible(true);
        previewThread.start();
    }

    private void exportAsPDF(boolean highQuality) {
        if (pdfFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ 请先导入PDF文件", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("merged.pdf"));
        chooser.setFileFilter(new FileNameExtensionFilter("📄 PDF文件", "pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File outputFile = chooser.getSelectedFile();
            if (!outputFile.getName().toLowerCase().endsWith(".pdf")) {
                outputFile = new File(outputFile.getParent(), outputFile.getName() + ".pdf");
            }

            // 创建进度对话框
            JDialog progressDialog = new JDialog(this, "⏳ 正在合并PDF...", false);
            progressDialog.setLayout(new BorderLayout());

            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setStringPainted(true);

            JButton cancelButton = new JButton("❌ 取消");
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.add(cancelButton);

            String modeText = highQuality ? "⭐ 高质量" : "⚡ 快速";
            progressDialog.add(new JLabel(modeText + " 合并PDF，请稍候...", SwingConstants.CENTER), BorderLayout.NORTH);
            progressDialog.add(progressBar, BorderLayout.CENTER);
            progressDialog.add(buttonPanel, BorderLayout.SOUTH);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(this);

            // 禁用相关按钮
            if (highQuality) {
                btnExportHighQuality.setEnabled(false);
            } else {
                btnExportFast.setEnabled(false);
            }

            // 在新线程中执行合并操作
            File finalOutputFile = outputFile;
            Thread mergeThread = new Thread(() -> {
                try {
                    progressDialog.setVisible(true);

                    if (highQuality) {
                        // 高质量合并
                        mergePDFsWithFonts(finalOutputFile, progressBar);
                    } else {
                        // 快速合并
                        PDFMergerUtility merger = new PDFMergerUtility();

                        int totalFiles = pdfFiles.size();
                        for (int i = 0; i < totalFiles; i++) {
                            final int progress = (int) ((i / (float) totalFiles) * 100);
                            SwingUtilities.invokeLater(() -> {
                                progressBar.setValue(progress);
                                progressBar.setString("🔄 正在处理文件 " + (progress/10 + 1) + "/10");
                            });

                            File pdfFile = pdfFiles.get(i);
                            merger.addSource(pdfFile);

                            if (Thread.currentThread().isInterrupted()) {
                                throw new IOException("合并被用户取消");
                            }

                            try {
                                Thread.sleep(50);
                            } catch (InterruptedException e) {
                                throw new IOException("合并被用户取消");
                            }
                        }

                        merger.setDestinationFileName(finalOutputFile.getAbsolutePath());
                        // 使用临时文件模式
                        merger.mergeDocuments(null);

                        SwingUtilities.invokeLater(() -> progressBar.setValue(100));
                    }

                    SwingUtilities.invokeLater(() -> {
                        progressDialog.dispose();
                        if (highQuality) {
                            btnExportHighQuality.setEnabled(true);
                        } else {
                            btnExportFast.setEnabled(true);
                        }

                        String message = highQuality ?
                            "✅ PDF高质量合并成功！所有字体已保留。\n📁 保存至: " + finalOutputFile.getAbsolutePath() :
                            "✅ PDF快速合并成功！\n📁 保存至: " + finalOutputFile.getAbsolutePath();
                        JOptionPane.showMessageDialog(this,
                            message, "成功", JOptionPane.INFORMATION_MESSAGE);
                    });

                } catch (Exception ex) {
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        progressDialog.dispose();
                        if (highQuality) {
                            btnExportHighQuality.setEnabled(true);
                        } else {
                            btnExportFast.setEnabled(true);
                        }
                        JOptionPane.showMessageDialog(this,
                            "❌ 合并失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                    });
                }
            });

            cancelButton.addActionListener(e -> {
                mergeThread.interrupt();
                progressDialog.dispose();
                if (highQuality) {
                    btnExportHighQuality.setEnabled(true);
                } else {
                    btnExportFast.setEnabled(true);
                }
            });

            progressDialog.setVisible(true);
            mergeThread.start();
        }
    }

    // 高质量合并PDF - 终极方案（通过转换为图片再转回PDF）
    private void mergePDFsWithFonts(File outputFile, JProgressBar progressBar) throws IOException {
        try (PDDocument mergedDoc = new PDDocument()) {
            int totalPages = 0;
            for (File pdfFile : pdfFiles) {
                try (PDDocument sourceDoc = Loader.loadPDF(pdfFile)) {
                    totalPages += sourceDoc.getNumberOfPages();
                }
            }

            int processedPages = 0;
            for (File pdfFile : pdfFiles) {
                try (PDDocument sourceDoc = Loader.loadPDF(pdfFile)) {
                    PDFRenderer renderer = new PDFRenderer(sourceDoc);

                    for (int page = 0; page < sourceDoc.getNumberOfPages(); page++) {
                        // 将PDF页面转换为图片（300 DPI高质量）
                        BufferedImage image = renderer.renderImageWithDPI(page, 300, ImageType.RGB);

                        // 获取原始页面尺寸
                        PDPage sourcePage = sourceDoc.getPage(page);
                        PDRectangle pageSize = sourcePage.getMediaBox();

                        // 创建新页面
                        PDPage newPage = new PDPage(pageSize);
                        mergedDoc.addPage(newPage);

                        // 将图片绘制到PDF页面
                        try (PDPageContentStream contentStream = new PDPageContentStream(mergedDoc, newPage)) {
                            // 将图片转换为PDF可用的格式
                            PDImageXObject pdImage = LosslessFactory.createFromImage(mergedDoc, image);

                            // 将图片缩放到适合页面
                            float scale = Math.min(
                                    pageSize.getWidth() / pdImage.getWidth(),
                                    pageSize.getHeight() / pdImage.getHeight()
                            );

                            float x = (pageSize.getWidth() - pdImage.getWidth() * scale) / 2;
                            float y = (pageSize.getHeight() - pdImage.getHeight() * scale) / 2;

                            contentStream.drawImage(pdImage, x, y,
                                    pdImage.getWidth() * scale,
                                    pdImage.getHeight() * scale);
                        }

                        processedPages++;
                        final int progress = (int) ((processedPages / (float) totalPages) * 100);
                        int finalProcessedPages = processedPages;
                        int finalTotalPages = totalPages;
                        SwingUtilities.invokeLater(() -> {
                            progressBar.setValue(progress);
                            progressBar.setString("🔄 正在转换页面 " + finalProcessedPages + "/" + finalTotalPages);
                        });

                        if (Thread.currentThread().isInterrupted()) {
                            throw new IOException("合并被用户取消");
                        }
                    }
                }
            }

            mergedDoc.save(outputFile);

        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("高质量合并失败: " + e.getMessage());
        }
    }

    private void exportAsImages() {
        if (pdfFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ 请先导入PDF文件", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String mode = ((String) imageExportMode.getSelectedItem()).replaceAll("[^\\x00-\\x7F]", "").trim();
        int dpi = (Integer) dpiSpinner.getValue();

        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("📁 选择保存图片的目录");

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File outputDir = chooser.getSelectedFile();

            // 创建进度对话框
            JDialog progressDialog = new JDialog(this, "⏳ 正在导出图片...", false);
            progressDialog.setLayout(new BorderLayout());

            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setStringPainted(true);

            JButton cancelButton = new JButton("❌ 取消");
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.add(cancelButton);

            progressDialog.add(new JLabel("🖼️ 正在导出图片，请稍候...", SwingConstants.CENTER), BorderLayout.NORTH);
            progressDialog.add(progressBar, BorderLayout.CENTER);
            progressDialog.add(buttonPanel, BorderLayout.SOUTH);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(this);

            btnExportImages.setEnabled(false);

            Thread exportThread = new Thread(() -> {
                try {
                    // 计算总页数
                    int totalPages = 0;
                    for (File pdfFile : pdfFiles) {
                        try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                            totalPages += doc.getNumberOfPages();
                        }
                    }

                    if (totalPages == 0) {
                        throw new IOException("没有找到可导出的页面");
                    }

                    progressDialog.setVisible(true);

                    if ("每页一张图".equals(mode)) {
                        exportAsSinglePages(outputDir, dpi, progressBar, totalPages);
                    } else {
                        exportAsLongImage(outputDir, dpi, progressBar, totalPages);
                    }

                    SwingUtilities.invokeLater(() -> {
                        progressDialog.dispose();
                        btnExportImages.setEnabled(true);
                        JOptionPane.showMessageDialog(this,
                            "✅ 图片导出成功！\n📁 保存至: " + outputDir.getAbsolutePath(),
                            "成功", JOptionPane.INFORMATION_MESSAGE);
                    });

                } catch (Exception ex) {
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        progressDialog.dispose();
                        btnExportImages.setEnabled(true);
                        JOptionPane.showMessageDialog(this,
                            "❌ 导出失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                    });
                }
            });

            cancelButton.addActionListener(e -> {
                exportThread.interrupt();
                progressDialog.dispose();
                btnExportImages.setEnabled(true);
            });

            progressDialog.setVisible(true);
            exportThread.start();
        }
    }

    private void exportAsSinglePages(File outputDir, int dpi, JProgressBar progressBar, int totalPages) throws IOException {
        int processedPages = 0;
        int fileIndex = 1;

        for (File pdfFile : pdfFiles) {
            if (Thread.currentThread().isInterrupted()) {
                throw new IOException("导出被用户取消");
            }

            try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                PDFRenderer renderer = new PDFRenderer(doc);
                String baseName = pdfFile.getName().replace(".pdf", "");

                for (int page = 0; page < doc.getNumberOfPages(); page++) {
                    BufferedImage image = renderer.renderImageWithDPI(page, dpi, ImageType.RGB);
                    File outputFile = new File(outputDir,
                        String.format("%s_%d_page_%d.png", baseName, fileIndex, page + 1));
                    javax.imageio.ImageIO.write(image, "PNG", outputFile);

                    processedPages++;
                    final int progress = (int) ((processedPages / (float) totalPages) * 100);
                    int finalProcessedPages = processedPages;
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setValue(progress);
                        progressBar.setString("✅ 已导出 " + finalProcessedPages + "/" + totalPages + " 页");
                    });
                }
                fileIndex++;
            }
        }
    }

    private void exportAsLongImage(File outputDir, int dpi, JProgressBar progressBar, int totalPages) throws IOException {
        List<BufferedImage> allPageImages = new ArrayList<>();
        int maxWidth = 0;
        int totalHeight = 0;

        int processedPages = 0;
        for (File pdfFile : pdfFiles) {
            if (Thread.currentThread().isInterrupted()) {
                throw new IOException("导出被用户取消");
            }

            try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                PDFRenderer renderer = new PDFRenderer(doc);

                for (int page = 0; page < doc.getNumberOfPages(); page++) {
                    BufferedImage pageImage = renderer.renderImageWithDPI(page, dpi, ImageType.RGB);
                    allPageImages.add(pageImage);
                    maxWidth = Math.max(maxWidth, pageImage.getWidth());
                    totalHeight += pageImage.getHeight();

                    processedPages++;
                    final int progress = (int) ((processedPages / (float) totalPages) * 100);
                    int finalProcessedPages = processedPages;
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setValue(progress);
                        progressBar.setString("🔄 正在渲染 " + finalProcessedPages + "/" + totalPages + " 页");
                    });
                }
            }
        }

        // 创建长图
        BufferedImage longImage = new BufferedImage(maxWidth, totalHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = longImage.createGraphics();

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, maxWidth, totalHeight);

        int currentY = 0;
        for (BufferedImage pageImage : allPageImages) {
            int x = (maxWidth - pageImage.getWidth()) / 2;
            g2d.drawImage(pageImage, x, currentY, null);
            currentY += pageImage.getHeight();
        }

        g2d.dispose();

        File outputFile = new File(outputDir, "merged_long_image.png");
        javax.imageio.ImageIO.write(longImage, "PNG", outputFile);
    }

    private void clearList() {
        pdfFiles.clear();
        listModel.clear();
        mergePreviewPanel.removeAll();
        mergePreviewPanel.add(new JLabel("👀 点击左侧PDF文件预览单个页面", SwingConstants.CENTER), BorderLayout.CENTER);
        mergePreviewPanel.revalidate();
        mergePreviewPanel.repaint();

        imagePreviewPanel.removeAll();
        imagePreviewPanel.add(new JLabel("👀 点击左侧PDF文件预览单个页面", SwingConstants.CENTER), BorderLayout.CENTER);
        imagePreviewPanel.revalidate();
        imagePreviewPanel.repaint();
    }
}
