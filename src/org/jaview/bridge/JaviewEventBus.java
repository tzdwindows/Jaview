package org.jaview.bridge;

public interface JaviewEventBus {
    enum EventTag {
        // --- 1. 基础生命周期 (Lifecycle) ---
        PAGE_STARTED,           // 页面开始加载 (wxEVT_WEBVIEW_NAVIGATING)
        PAGE_FINISHED,          // 页面加载完成 (wxEVT_WEBVIEW_NAVIGATED)
        LOAD_ERROR,             // 加载失败 (wxEVT_WEBVIEW_ERROR)
        PAGE_RELOADED,          // 页面重载

        // --- 2. 交互与 UI 事件 (Interactions) ---
        ON_JS_PROMPT,           // JS 弹出输入框
        ON_JS_ALERT,            // JS 弹窗
        ON_JS_CONFIRM,          // JS 确认框
        ON_CONTEXT_MENU,        // 右键菜单弹出 (拦截用)
        ON_NEW_WINDOW,          // 尝试打开新窗口 (window.open)

        // --- 3. 状态与元数据 (Metadata) ---
        ON_RECEIVED_TITLE,      // 收到标题更新 (wxEVT_WEBVIEW_TITLE_CHANGED)
        ON_PROGRESS_CHANGED,    // 加载进度变更
        ON_FAVICON_CHANGED,     // 图标变更
        ON_STATUS_TEXT_CHANGED, // 状态栏文字变更 (如鼠标悬停链接时)

        // --- 4. 导航与资源控制 (Navigation) ---
        ON_URL_CHANGED,         // URL 发生跳转
        ON_BEFORE_RESOURCE_LOAD,// 资源加载前拦截 (用于去广告或缓存)
        ON_DOWNLOAD_START,      // 下载任务开始
        ON_HISTORY_CHANGED,     // 历史记录变更 (前进/后退状态)

        // --- 5. 跨语言通信 (Bridge) ---
        ON_MESSAGE_RECEIVED,    // 收到来自 JS 的消息 (window.wx.postMessage)
        ON_CONSOLE_MESSAGE,     // 捕获到控制台日志 (Log/Warn/Error)

        // --- 6. 渲染与系统安全 (System) ---
        ON_RENDER_PROCESS_TERMINATED, // 渲染进程崩溃
        ON_FULLSCREEN_CHANGE,         // 全屏切换
        ON_PERMISSION_REQUEST,        // 权限请求（摄像头、定位等）
        ON_SSL_ERROR,                 // SSL 证书错误
        ON_DPI_CHANGED                // 屏幕缩放比变更
    };

    /**
     * 发送事件
     * @param tag 标签
     * @param data 数据 (例如: String url, Integer progress, String title)
     * @return 返回执行结果
     */
    Object put(EventTag tag, Object... data);
}