package org.jaview.logging;

public class LogBridge {
    /**
     * 依然由 C++ JNI 直接调用
     */
    public static void dispatchNativeLog(int level, String tag, String message) {
        JaviewLog.Level jLevel = switch (level) {
            case 0 -> JaviewLog.Level.DEBUG;
            case 2 -> JaviewLog.Level.WARN;
            case 3 -> JaviewLog.Level.ERROR;
            default -> JaviewLog.Level.INFO;
        };
        JaviewLog.log(jLevel, tag, "[C++] " + message);
    }
}