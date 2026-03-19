package org.jaview.core;

import org.jaview.bridge.JaviewEventBus;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class JaviewTest {
    public static void main(String[] args) throws Exception {
        Thread.sleep(1000);
        System.load("C:\\Users\\tzdwindows 7\\source\\repos\\jaview\\x64\\Release\\jaview.dll");
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Jaview 生产级测试");
            frame.setSize(1024, 768);
            frame.setLayout(new BorderLayout());
            Canvas webCanvas = new Canvas();
            webCanvas.setBackground(Color.BLACK);
            webCanvas.setIgnoreRepaint(true);
            frame.add(webCanvas, BorderLayout.CENTER);
            frame.setVisible(true);
            Browser browser = new Browser();
            browser.bindToCanvas(webCanvas);
            browser.setEventBus((JaviewEventBus) (tag, data) -> {
                System.out.println("Event: " + tag);
                return null;
            });
            Page page = browser.createPage("https://mirrors.tuna.tsinghua.edu.cn/Adoptium/11/jdk/x64/windows/OpenJDK11U-jdk_x64_windows_hotspot_11.0.29_7.zip");
            page.openConsole();
            browser.runLoop();
            browser.syncSize();
        });
    }
}