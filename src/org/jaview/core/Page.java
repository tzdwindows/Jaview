package org.jaview.core;

import org.jaview.bridge.JaviewBridge;
import org.jaview.bridge._JaviewPage;

public class Page {
    private final long browserHandle;
    private final _JaviewPage nativePage;
    private boolean isDestroyed = false;

    /**
     * 内部构造，由 Browser 类调用
     */
    protected Page(long browserHandle, _JaviewPage nativePage) {
        this.browserHandle = browserHandle;
        this.nativePage = nativePage;
    }

    /**
     * 获取页面原生句柄
     */
    public long getHandle() {
        return nativePage.getPageHand();
    }

    /**
     * 加载新 URL 或重新加载
     */
    public void load(String url) {
        checkState();
        JaviewBridge.reloadPageBrowser(this.browserHandle, nativePage.getPageHand(), url);
    }

    /**
     * 刷新当前页面
     */
    public void refresh() {
        checkState();
        JaviewBridge.refreshPage(nativePage.getPageHand());
    }

    /**
     * 执行 JavaScript 脚本
     */
    public void executeJS(String script) {
        checkState();
        JaviewBridge.executeJavaScript(nativePage.getPageHand(), script);
    }

    /**
     * 打开开发者工具控制台
     */
    public void openConsole() {
        checkState();
        JaviewBridge.openConsole(nativePage.getPageHand());
    }

    /**
     * 发送鼠标移动事件
     */
    public void sendMouseMove(int x, int y) {
        checkState();
        JaviewBridge.sendMouseMove(nativePage.getPageHand(), x, y);
    }

    /**
     * 销毁当前页面
     */
    public void destroy() {
        if (!isDestroyed) {
            JaviewBridge.destroyPage(nativePage.getPageHand());
            isDestroyed = true;
        }
    }

    private void checkState() {
        if (isDestroyed) {
            throw new IllegalStateException("Page instance has already been destroyed.");
        }
    }
}