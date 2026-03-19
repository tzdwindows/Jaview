package org.jaview.core;

import org.jaview.bridge.JaviewBridge;
import org.jaview.bridge._JaviewPage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class Browser {
    private final long handle;
    private boolean isDestroyed = false;

    public Browser() {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException(
                    "Browser must be created on the Event Dispatch Thread (SwingUtilities.invokeLater). " +
                            "Current thread: " + Thread.currentThread().getName()
            );
        }
        this.handle = JaviewBridge.createBrowser();
    }

    public void bindToCanvas(Canvas canvas) {
        checkState();
        canvas.setFocusable(true);
        canvas.setBackground(Color.BLACK);
        canvas.setIgnoreRepaint(true);
        JaviewBridge.bindCanvas(this.handle, canvas);
        canvas.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> JaviewBridge.syncSize(handle));
            }
        });
    }

    public void setEventBus(Object bus) {
        checkState();
        JaviewBridge.setEventBus(this.handle, bus);
    }

    public Page createPage(String url) {
        checkState();
        _JaviewPage p = JaviewBridge.createPageBrowser(this.handle, url);
        return p != null ? new Page(this.handle, p) : null;
    }

    public void runLoop() {
        if (!isDestroyed) {
            Timer timer = new Timer(15, e -> {
                JaviewBridge.runLoop(this.handle);
            });
            timer.start();
        }
    }

    public void syncSize() {
        if (!isDestroyed) JaviewBridge.syncSize(this.handle);
    }

    public void destroy() {
        if (!isDestroyed) {
            JaviewBridge.destroyBrowser(this.handle);
            isDestroyed = true;
        }
    }

    private void checkState() {
        if (isDestroyed) throw new IllegalStateException("Browser destroyed");
    }
}