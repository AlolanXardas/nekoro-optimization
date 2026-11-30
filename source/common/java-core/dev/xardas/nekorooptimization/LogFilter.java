package dev.xardas.nekorooptimization;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.filter.AbstractFilter;

/** Hides log lines listed in the config (log_filter), and shows where the lines listed in "trace" come from. */
final class LogFilter extends AbstractFilter {
    private final List<String> phrases;
    private final List<Pattern> patterns;
    private final List<String> trace;
    private final Set<String> traced = ConcurrentHashMap.newKeySet();
    private final ThreadLocal<Boolean> tracing = ThreadLocal.withInitial(() -> false);

    private LogFilter(List<String> phrases, List<Pattern> patterns, List<String> trace) {
        this.phrases = phrases;
        this.patterns = patterns;
        this.trace = trace;
    }

    static void install() {
        OptimizationConfig config = OptimizationConfig.get();
        List<Pattern> patterns = new ArrayList<>();
        for (String regex : config.logRegex) {
            try {
                patterns.add(Pattern.compile(regex));
            } catch (PatternSyntaxException e) {
                NekoroOptimization.LOGGER.warn("Ignoring invalid log_filter regex '{}': {}", regex, e.getMessage());
            }
        }
        if (config.logPhrases.isEmpty() && patterns.isEmpty() && config.logTrace.isEmpty()) return;
        LogFilter filter = new LogFilter(List.copyOf(config.logPhrases), patterns, List.copyOf(config.logTrace));
        try {
            if (LogManager.getRootLogger() instanceof org.apache.logging.log4j.core.Logger root) root.addFilter(filter);
            if (LogManager.getContext(false) instanceof LoggerContext context) {
                for (LoggerConfig logger : context.getConfiguration().getLoggers().values()) logger.addFilter(filter);
                context.getConfiguration().getRootLogger().addFilter(filter);
            }
        } catch (RuntimeException e) {
            NekoroOptimization.LOGGER.warn("Could not install the log filter", e);
        }
    }

    @Override
    public Filter.Result filter(LogEvent event) {
        String message = event.getMessage() == null ? null : event.getMessage().getFormattedMessage();
        if (message == null) return Filter.Result.NEUTRAL;
        if (!trace.isEmpty() && !tracing.get()) {
            for (String phrase : trace) {
                if (message.contains(phrase) && traced.add(phrase)) {
                    tracing.set(true);
                    try {
                        NekoroOptimization.LOGGER.warn("[log_filter trace] '{}' was logged by:", phrase, new Throwable("call stack"));
                    } finally {
                        tracing.set(false);
                    }
                }
            }
        }
        for (String phrase : phrases) {
            if (message.contains(phrase)) return Filter.Result.DENY;
        }
        for (Pattern pattern : patterns) {
            if (pattern.matcher(message).find()) return Filter.Result.DENY;
        }
        return Filter.Result.NEUTRAL;
    }
}
