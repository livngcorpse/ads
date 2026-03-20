package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Logging service for the financial transaction system.
 * Supports different log levels and maintains a circular buffer of recent logs.
 *
 * @author Financial System
 * @version 1.0
 */
public class LoggingService {
    private static final int DEFAULT_BUFFER_SIZE = 1000;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final Deque<LogEntry> logBuffer;
    private final int bufferSize;
    private int infoCount;
    private int warningCount;
    private int errorCount;

    /**
     * Creates a new LoggingService with default buffer size.
     */
    public LoggingService() {
        this(DEFAULT_BUFFER_SIZE);
    }

    /**
     * Creates a new LoggingService with specified buffer size.
     *
     * @param bufferSize Maximum number of log entries to retain
     */
    public LoggingService(int bufferSize) {
        this.logBuffer = new ArrayDeque<>(bufferSize);
        this.bufferSize = bufferSize;
        this.infoCount = 0;
        this.warningCount = 0;
        this.errorCount = 0;
    }

    /**
     * Logs an informational message.
     *
     * Time Complexity: O(1) amortized
     *
     * @param message Log message
     */
    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    /**
     * Logs a warning message.
     *
     * Time Complexity: O(1) amortized
     *
     * @param message Log message
     */
    public void warning(String message) {
        log(LogLevel.WARNING, message);
    }

    /**
     * Logs an error message.
     *
     * Time Complexity: O(1) amortized
     *
     * @param message Log message
     */
    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    /**
     * Logs a message with the specified level.
     *
     * Time Complexity: O(1) amortized
     *
     * @param level Log level
     * @param message Log message
     */
    private void log(LogLevel level, String message) {
        LogEntry entry = new LogEntry(level, message, LocalDateTime.now());

        if (logBuffer.size() >= bufferSize) {
            logBuffer.pollFirst(); // Remove oldest entry
        }
        logBuffer.offer(entry);

        // Update counters
        switch (level) {
            case INFO:
                infoCount++;
                break;
            case WARNING:
                warningCount++;
                break;
            case ERROR:
                errorCount++;
                break;
        }

        // Print to console
        System.out.println(entry);
    }

    /**
     * Returns the number of log entries.
     *
     * Time Complexity: O(1)
     *
     * @return Number of log entries
     */
    public int size() {
        return logBuffer.size();
    }

    /**
     * Returns the last n log entries.
     *
     * Time Complexity: O(n)
     *
     * @param count Number of entries to retrieve
     * @return List of log entries
     */
    public java.util.List<LogEntry> getRecentLogs(int count) {
        int actualCount = Math.min(count, logBuffer.size());
        java.util.List<LogEntry> result = new java.util.ArrayList<>(actualCount);

        java.util.Iterator<LogEntry> iterator = logBuffer.iterator();
        for (int i = 0; i < actualCount && iterator.hasNext(); i++) {
            result.add(iterator.next());
        }

        return result;
    }

    /**
     * Returns log entries filtered by level.
     *
     * Time Complexity: O(n)
     *
     * @param level Log level to filter
     * @return List of matching log entries
     */
    public java.util.List<LogEntry> getLogsByLevel(LogLevel level) {
        java.util.List<LogEntry> result = new java.util.ArrayList<>();

        for (LogEntry entry : logBuffer) {
            if (entry.getLevel() == level) {
                result.add(entry);
            }
        }

        return result;
    }

    /**
     * Clears all log entries.
     *
     * Time Complexity: O(1)
     */
    public void clear() {
        logBuffer.clear();
        infoCount = 0;
        warningCount = 0;
        errorCount = 0;
    }

    /**
     * Returns statistics about the logs.
     *
     * Time Complexity: O(1)
     *
     * @return String with log statistics
     */
    public String getStatistics() {
        int total = infoCount + warningCount + errorCount;
        return String.format("LoggingService{total=%d, info=%d, warning=%d, error=%d, buffer=%d/%d}",
                total, infoCount, warningCount, errorCount, logBuffer.size(), bufferSize);
    }

    // ==================== Inner Classes ====================

    /**
     * Log entry class.
     */
    public static class LogEntry {
        private final LogLevel level;
        private final String message;
        private final LocalDateTime timestamp;

        public LogEntry(LogLevel level, String message, LocalDateTime timestamp) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
        }

        public LogLevel getLevel() {
            return level;
        }

        public String getMessage() {
            return message;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        @Override
        public String toString() {
            String levelPrefix;
            switch (level) {
                case ERROR:
                    levelPrefix = "[ERROR]";
                    break;
                case WARNING:
                    levelPrefix = "[WARN ]";
                    break;
                case INFO:
                default:
                    levelPrefix = "[INFO ]";
                    break;
            }
            return String.format("%s %s %s", FORMATTER.format(timestamp), levelPrefix, message);
        }
    }

    /**
     * Log levels enum.
     */
    public enum LogLevel {
        INFO,
        WARNING,
        ERROR
    }
}
