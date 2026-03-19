package org.jaview.logging;

interface LogStrategy {
    void log(JaviewLog.Level level, String tag, String message);
}