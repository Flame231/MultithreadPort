package org.example.port.logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/** Formats records on the calling thread of the synchronous ConsoleHandler. */
public final class ThreadAwareFormatter extends Formatter {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss.SSSXXX")
            .withZone(ZoneId.systemDefault());

    @Override
    public String format(LogRecord record) {
        String message = String.format("%s %-7s [%s] %s - %s%n",
                TIMESTAMP_FORMAT.format(record.getInstant()), record.getLevel().getName(),
                Thread.currentThread().getName(), record.getLoggerName(), formatMessage(record));
        if (record.getThrown() == null) {
            return message;
        }
        StringWriter stackTrace = new StringWriter();
        record.getThrown().printStackTrace(new PrintWriter(stackTrace));
        return message + stackTrace;
    }
}
