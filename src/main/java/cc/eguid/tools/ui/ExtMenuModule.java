package cc.eguid.tools.ui;

import cc.eguid.tools.config.AppConfig;
import cc.eguid.tools.config.ConfigKeys;
import cc.eguid.tools.log.AppLogger;
import cc.eguid.tools.utils.GiteeVersionChecker;

import javax.swing.*;
import java.awt.*;

public class ExtMenuModule {
    JMenuBar menuBar;
    JMenu aboutMenu;
    JMenu helpMenu;

    static final String EMOJI_INFO = "\u2139"; // ℹ️
    static final String EMOJI_HELP = "\u2753"; // ❓

    // 创建菜单栏
    public JMenuBar  createMenuBar() {
         menuBar = new JMenuBar();
        aboutMenu= new JMenu(EMOJI_INFO+"关于");
        // 帮助菜单
        helpMenu = new JMenu(EMOJI_HELP + " 帮助");

        // 关于菜单项
        JMenuItem aboutItem = new JMenuItem("关于软件");
        aboutItem.addActionListener(e -> showAboutDialog());
        aboutMenu.add(aboutItem);
        JMenuItem updateItem = new JMenuItem("软件更新");
        updateItem.addActionListener(e -> showUpdateDialog());
        aboutMenu.add(updateItem);
        menuBar.add(aboutMenu);

        // 使用说明菜单项
        JMenuItem usageItem = new JMenuItem("使用说明");
        usageItem.addActionListener(e -> showUsageDialog());
        helpMenu.add(usageItem);
        menuBar.add(helpMenu);
        return menuBar;
    }

    //logo配置
    private static final String GZH_RESOURCE = "/gzh.jpg";
    // 显示关于对话框
    void showAboutDialog() {
        String base64Img="https://gitee.com/eguid/java-nssm-service-manager/raw/master/wxgzh.jpg";
        // 初始化配置
        AppConfig config = AppConfig.getInstance();
        String publishDate=config.getString(ConfigKeys.APP_PUBLISHDATE);
        String appName=config.getString(ConfigKeys.APP_NAME);
        String appVersion =config.getString(ConfigKeys.APP_VERSION);
        String publish= config.getString(ConfigKeys.APP_PUBLISH);
        String aboutText =
                "<html>" +
                        "<div style='font-size:14px;'>" +
                        "<h2 style='color:#0066CC; text-align:center;'>PDF合并转换工具（"+appName+"）</h2>" +
                        "<div style='margin:20px; line-height:1.6;'>" +
                        "<p><b>版本:</b> v"+appVersion+"</p>" +
                        "<p><b>发布日期:</b> "+publishDate+"</p>" +
                        "<p><b>作者:</b> eguid</p>" +
                        "<p><b>微信公众号:</b>&nbsp eguid &nbsp&nbsp" +
                        "<img alt='' width='100' height='100' src='"+base64Img+"'> </p>" +
                        "<p><b>问题反馈:</b> <a href='"+publish+"/issues'>反馈功能改进建议，反馈遇到的bug问题</a></p>" +
                        "</ul>" +
                        "<hr>" +
                        "</div>" +
                        "<p style='text-align:center; color:#666;'>Copyright © 2025 eguid. All rights reserved.</p>" +
                        "</div>" +
                        "</html>";

        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setText(aboutText);
        textPane.setEditable(false);
        textPane.setBackground(new Color(240, 245, 255));
        textPane.setCaretPosition(0);

        // 添加超链接支持
        textPane.addHyperlinkListener(e -> {
            if (e.getEventType() == javax.swing.event.HyperlinkEvent.EventType.ACTIVATED) {
                try {
                    Desktop.getDesktop().browse(e.getURL().toURI());
                } catch (Exception ex) {
                    AppLogger.error("打开链接失败: " + ex.getMessage());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(null, scrollPane,
                "关于软件", JOptionPane.NO_OPTION);
    }

    void showUpdateDialog(){
        boolean hasUpdate= GiteeVersionChecker.checkVersion();
        AppConfig config = AppConfig.getInstance();
        String publishDate=config.getString(ConfigKeys.APP_PUBLISHDATE);
        String appName=config.getString(ConfigKeys.APP_NAME);
        String appVersion =config.getString(ConfigKeys.APP_VERSION);
        String publish= config.getString(ConfigKeys.APP_PUBLISH);

        String updateText="<html>" +
                "<div style='font-size:14px;'>" +
                "<h2 style='color:#0066CC; text-align:center;'>检查更新</h2>" +
                "<div style='margin:20px; line-height:1.6;'>" +
                "<p style='text-align:center'> 您当前已经是最新版本 </p>" +
                "<p ><b>当前版本:</b> v"+appVersion+"</p>" +
                "<p ><b>发布日期:</b> "+publishDate+"</p>" +
                "</div>" +
                "</div>" +
                "</html>";
        if(hasUpdate){
            String newVersion=GiteeVersionChecker.getLatestVersion();
            updateText="<html>" +
                    "<div style='font-size:14px;'>" +
                    "<h2 style='color:#0066CC; text-align:center'>检查更新</h2>" +
                    "<div style='margin:20px; line-height:1.6;'>" +
                    "<p> 您当前不是最新版本，可以进行下载更新。 </p>" +
                    "<p><b>最新版本:</b> v"+ newVersion+"</p>" +
                    "<p><b>最新版本下载地址:</b> <a href='"+publish+"/releases'>点击跳转到软件下载页面</a></p>" +
                    "</div>" +
                    "</div>" +
                    "</html>";
        }

        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setText(updateText);
        textPane.setEditable(false);
        textPane.setBackground(new Color(240, 245, 255));
        textPane.setCaretPosition(0);

        // 添加超链接支持
        textPane.addHyperlinkListener(e -> {
            if (e.getEventType() == javax.swing.event.HyperlinkEvent.EventType.ACTIVATED) {
                try {
                    Desktop.getDesktop().browse(e.getURL().toURI());
                } catch (Exception ex) {
                    AppLogger.error("打开链接失败: " + ex.getMessage());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setPreferredSize(new Dimension(500, 250));

        JOptionPane.showMessageDialog(null,scrollPane,"软件更新",JOptionPane.NO_OPTION);
    }
    // 显示使用说明对话框
    void showUsageDialog() {
        String usageText =
                "<html>" +
                        "<div style='font-size:14px;'>" +
                        "<h3 style='color:#0066CC;'>使用说明</h3>" +
                        "<div style='margin:15px; line-height:1.6;'>" +
                        "<p><b>1. 合并PDF:</b></p>" +
                        "<ul>" +
                        "<li>加载到左侧PDF列表的都是待合并的PDF，如果不是要合并的需要先清空，然后重新添加进去</li>" +
                        "<li>点击合并即可合并pdf到指定路径</li>" +
                        "</ul>" +
                        "<p><b>2. PDF转换为图片:</b></p>" +
                        "<ul>" +
                        "<li>将pdf转换为图片格式</li>" +
                        "<li>有两种模式，1、单张模式；2、长图模式</li>" +
                        "<li>单张模式：每个pdf文件保存为一张图片</li>" +
                        "<li>长图模式：所有pdf合并为一张长图片</li>" +
                        "</ul>" +
                        "</div>" +
                        "</div>" +
                        "</html>";

        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setText(usageText);
        textPane.setEditable(false);
        textPane.setBackground(new Color(255, 255, 240));
        textPane.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(null, scrollPane,
                "使用说明", JOptionPane.INFORMATION_MESSAGE);
    }
}
