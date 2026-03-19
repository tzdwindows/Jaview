package org.jaview.bridge;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;

public class JaviewTest {

    private static long browserHand = 0; // 提为静态变量方便线程访问

    public static void main(String[] args) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        // 加载 DLL
        System.load("C:\\Users\\tzdwindows 7\\source\\repos\\jaview\\x64\\Release\\jaview.dll");

        // 1. 创建 UI
        JFrame frame = new JFrame("Jaview 跨语言浏览器引擎测试");
        frame.setSize(1024, 768);
        frame.setLayout(new BorderLayout());

        Canvas webCanvas = new Canvas();
        webCanvas.setFocusable(true);
        webCanvas.setBackground(Color.BLACK);
        webCanvas.setIgnoreRepaint(true);
        // 关键：告诉 Swing 不要干涉 Canvas 的重绘，全部交给 C++
        webCanvas.setIgnoreRepaint(true);
        frame.add(webCanvas, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JTextField urlField = new JTextField("https://www.bing.com", 40);
        JButton btnGo = new JButton("跳转");
        controls.add(urlField);
        controls.add(btnGo);
        frame.add(controls, BorderLayout.NORTH);

        // --- 核心：确保窗口显示后再初始化 C++ ---
        frame.setVisible(true);

        // 使用 SwingUtilities 确保在 GUI 线程准备就绪后操作
        SwingUtilities.invokeLater(() -> {
            try {
                // A. 初始化
                browserHand = JaviewBridge.createBrowser();
                JaviewBridge.bindCanvas(browserHand, webCanvas);
                JaviewEventBus eventBus = (tag, data) -> {
                    System.out.println("Event: " + tag + " Data: " + Arrays.toString(data));
                    return null;
                };
                JaviewBridge.setEventBus(browserHand, eventBus);
                _JaviewPage page = JaviewBridge.createPageBrowser(browserHand, urlField.getText());

                webCanvas.addComponentListener(new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        SwingUtilities.invokeLater(() -> JaviewBridge.syncSize(browserHand));
                    }
                });

                // D. 按钮逻辑
                btnGo.addActionListener(e -> {
                    JaviewBridge.reloadPageBrowser(browserHand, page.getPageHand(), urlField.getText());
                });
                JaviewBridge.openConsole(page.getPageHand());
                // E. 退出清理
                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        browserHand = 0; // 停止线程循环
                        System.exit(0);
                    }
                });

                Timer timer = new Timer(15, e -> {
                    if (browserHand != 0) {
                        JaviewBridge.runLoop(browserHand);
                    }
                });
                timer.start();

                // 窗口关闭时停止 Timer
                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        timer.stop(); // 停止计时器
                        browserHand = 0;
                        System.exit(0);
                    }
                });

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}