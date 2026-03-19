package org.jaview.bridge;

import org.jaview.loader.LibraryLoader;
import java.awt.*;

public class JaviewBridge {

    static {
        //LibraryLoader.load();
        System.load("C:\\Users\\tzdwindows 7\\source\\repos\\jaview\\x64\\Release\\jaview.dll");
    }

    /**
     * 创建浏览器主实例
     * @return 句柄 (webview_t 指针)
     */
    public static native long createBrowser();

    /**
     * 创建并加载一个页面
     * 这里返回 _JaviewPage 对象。
     */
    public static native _JaviewPage createPageBrowser(long hand, String url);

    /**
     * 重新加载页面或导航到新 URL
     */
    public static native void reloadPageBrowser(long browserHand, long pageHand, String url);

    /**
     * 获取所有页面（如果底层支持多实例管理）
     */
    public static native _JaviewPage[] getAllPage(long hand);

    /**
     * 将 WebView 嵌入到 Java 的 Canvas 中
     * 注意：这通常需要 C++ 层获取 Canvas 的 HWND 并作为 WebView 的父窗口
     */
    public static native void bindCanvas(long hand, Canvas canvas);

    /**
     * 全局事件总线设置
     */
    public static native void setEventBus(long hand, Object bus);

    public static native void refreshPage(long pageHand);

    public static native void executeJavaScript(long pageHand, String script);

    public static native void openConsole(long pageHand);

    public static native void destroyPage(long pageHand);

    public static native void destroyBrowser(long hand);

    public static native void runLoop(long hand);

    public static native void syncSize(long browserHand);

    /**
     * 开启离屏渲染模式
     * @param width 网页宽度
     * @param height 网页高度
     */
    public static native void enableOSR(long pageHand, int width, int height);

    /**
     * 将网页当前的像素数据更新到指定的 OpenGL 纹理 ID 上
     * 这个方法通常在 MC 的 RenderTick 中调用
     * @param pageHand 页面句柄
     * @param textureId OpenGL 纹理 ID (由 glGenTextures 生成)
     */
    public static native void updateTexture(long pageHand, int textureId);
    public static native void sendMouseMove(long pageHand, int x, int y);
}