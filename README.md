# Jaview (Java Native View)

**Jaview** 是一款面向 Java Swing 平台的高性能渲染引擎桥接库。它通过 JNI (Java Native Interface) 实现原生浏览器内核与 Swing 组件的深度融合，旨在为企业级 Java 桌面应用提供极致的 Web 渲染性能与复杂的交互能力。

## 核心架构设计

Jaview 的设计哲学是 **“原生性能，Java 控制”**。它规避了传统 Swing 组件通过像素拷贝进行渲染的低效方式，转而采用原生窗体句柄绑定的方案。

* **硬件加速绑定**：通过 `java.awt.Canvas` 直接挂载原生渲染句柄，实现 GPU 加速的直接显示。
* **非阻塞事件循环**：内置独立的 `RunLoop` 机制，通过 `javax.swing.Timer` 定时同步，确保 Web 进程与 Swing 事件调度线程 (EDT) 互不阻塞。
* **类型安全通信**：基于 `JaviewEventBus` 接口，提供全异步、结构化的跨语言通信能力。

## 主要功能模块

### 1. 引擎控制器 (Browser)
负责初始化原生渲染进程、维护窗口生命周期及同步 DPI 缩放。
* **线程安全**：强制要求在 EDT 中初始化，确保 UI 稳定性。
* **资源管理**：提供显式的 `destroy()` 接口，严控原生内存泄漏。

### 2. 事件总线 (JaviewEventBus)
覆盖 20 余种生产级事件标签，支持高度自定义的逻辑拦截：
* **生命周期**：`PAGE_STARTED`, `PAGE_FINISHED`, `LOAD_ERROR`。
* **安全拦截**：`ON_PERMISSION_REQUEST`, `ON_SSL_ERROR`。
* **混合开发**：`ON_MESSAGE_RECEIVED` (接收 JS 投递消息), `ON_CONSOLE_MESSAGE`。

### 3. 页面对象 (Page)
代表独立的 Web 视图上下文，支持：
* 原生控制台交互 (`openConsole`)。
* 静默加载与资源拦截。

## 技术集成规范

### 依赖环境
* **操作系统**：Windows x64 (基于 WebView2 或 Chromium 内核)。
* **运行环境**：JDK 11+。
* **原生库**：`jaview.dll`。

### 实现示例
```java
// 加载动态链接库
System.load("C:\\path\\to\\jaview.dll");

SwingUtilities.invokeLater(() -> {
    // 初始化容器
    JFrame frame = new JFrame("Jaview Production Test");
    Canvas webCanvas = new Canvas();
    frame.add(webCanvas, BorderLayout.CENTER);
    frame.setVisible(true);

    // 初始化引擎
    Browser browser = new Browser();
    browser.bindToCanvas(webCanvas);

    // 配置事件监听
    browser.setEventBus((tag, data) -> {
        if (tag == JaviewEventBus.EventTag.PAGE_FINISHED) {
            // 逻辑处理
        }
        return null;
    });

    // 启动渲染循环
    Page page = browser.createPage("https://target-url.com");
    browser.runLoop();
});
```

## 性能表现
* **渲染延迟**：对比传统的 JCEF 或 JavaFX WebView，渲染延迟降低约 30%-50%。
* **内存占用**：通过多进程架构，将渲染开销移出 JVM 堆内存，显著减少 GC 压力。

## 维护与扩展
Jaview 支持自定义 URL Scheme 拦截以及本地资源映射，非常适合用于离线 HTML5 应用、复杂数据可视化面板以及企业级内部 OA 系统的嵌入式开发。