package org.jaview.logging;

import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

public class JaviewLog {
    public enum Level { DEBUG, INFO, WARN, ERROR }
    private static final LogStrategy strategy;

    static {
        if (isClassPresent("org.slf4j.Logger")) {
            try {
                strategy = new Slf4jStrategy();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if (isClassPresent("org.apache.logging.log4j.Logger")) {
            try {
                strategy = new Log4j2Strategy();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            strategy = new DefaultStrategy();
        }
        log(Level.INFO, "Jaview", "Selected logging strategy: " + strategy.getClass().getSimpleName());
    }

    private static boolean isClassPresent(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void log(String message) {
        if (strategy != null) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            String location = "Unknown";
            if (stackTrace.length > 2) {
                StackTraceElement caller = stackTrace[2];
                location = String.format("%s.%s(%s:%d)",
                        caller.getClassName(),
                        caller.getMethodName(),
                        caller.getFileName(),
                        caller.getLineNumber());
            }
            strategy.log(Level.INFO, location, message);
        }
    }

    public static void logError(String message) {
        if (strategy != null) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            String location = "Unknown";
            if (stackTrace.length > 2) {
                StackTraceElement caller = stackTrace[2];
                location = String.format("%s.%s(%s:%d)",
                        caller.getClassName(),
                        caller.getMethodName(),
                        caller.getFileName(),
                        caller.getLineNumber());
            }
            strategy.log(Level.ERROR, location, message);
        }
    }

    public static void logError(String message, Exception e) {
        if (strategy != null) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            String location = "Unknown";
            if (stackTrace.length > 2) {
                StackTraceElement caller = stackTrace[2];
                location = String.format("%s.%s(%s:%d)",
                        caller.getClassName(),
                        caller.getMethodName(),
                        caller.getFileName(),
                        caller.getLineNumber());
            }
            String fullMessage = (e != null)
                    ? message + " | Exception: " + e.toString()
                    : message;
            strategy.log(Level.ERROR, location, fullMessage);
        }
    }

    public static void logDebug(String message) {
        if (strategy != null) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            String location = "Unknown";
            if (stackTrace.length > 2) {
                StackTraceElement caller = stackTrace[2];
                location = String.format("%s.%s(%s:%d)",
                        caller.getClassName(),
                        caller.getMethodName(),
                        caller.getFileName(),
                        caller.getLineNumber());
            }
            strategy.log(Level.DEBUG, location, message);
        }
    }

    public static void log(Level level, String tag, String message) {
        if (strategy != null) {
            strategy.log(level, tag, message);
        }
    }
}

class Slf4jStrategy implements LogStrategy {
    private final ConcurrentHashMap<String, Object> loggerCache = new ConcurrentHashMap<>();
    private static Method getLoggerMethod;

    public Slf4jStrategy() throws Exception {
        Class<?> factoryClass = Class.forName("org.slf4j.LoggerFactory");
        getLoggerMethod = factoryClass.getMethod("getLogger", String.class);
    }

    @Override
    public void log(JaviewLog.Level level, String tag, String message) {
        try {
            Object logger = loggerCache.computeIfAbsent(tag, t -> {
                try { return getLoggerMethod.invoke(null, t); }
                catch (Exception e) { return null; }
            });

            if (logger == null) return;

            String methodName = level.name().toLowerCase();
            Method logMethod = logger.getClass().getMethod(methodName, String.class);
            logMethod.invoke(logger, message);
        } catch (Exception ignored) {}
    }
}

class Log4j2Strategy implements LogStrategy {
    private final ConcurrentHashMap<String, Object> loggerCache = new ConcurrentHashMap<>();
    private static Method getLoggerMethod;
    private static Class<?> levelClass;

    public Log4j2Strategy() throws Exception {
        Class<?> managerClass = Class.forName("org.apache.logging.log4j.LogManager");
        getLoggerMethod = managerClass.getMethod("getLogger", String.class);
        levelClass = Class.forName("org.apache.logging.log4j.Level");
    }

    @Override
    public void log(JaviewLog.Level level, String tag, String message) {
        try {
            Object logger = loggerCache.computeIfAbsent(tag, t -> {
                try { return getLoggerMethod.invoke(null, t); }
                catch (Exception e) { return null; }
            });

            if (logger == null) return;
            Object log4jLevel = levelClass.getField(level.name()).get(null);
            Method logMethod = logger.getClass().getMethod("log", levelClass, Object.class);
            logMethod.invoke(logger, log4jLevel, message);
        } catch (Exception ignored) {}
    }
}

class DefaultStrategy implements LogStrategy {
    @Override
    public void log(JaviewLog.Level level, String tag, String message) {
        String output = String.format("[%s/%s]: %s", level, tag, message);
        if (level == JaviewLog.Level.ERROR) {
            System.err.println(output);
        } else {
            System.out.println(output);
        }
    }
}