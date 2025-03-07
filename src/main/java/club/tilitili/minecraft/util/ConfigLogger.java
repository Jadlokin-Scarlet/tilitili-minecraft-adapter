package club.tilitili.minecraft.util;

import club.tilitili.minecraft.config.Config;
import org.slf4j.Logger;
import org.slf4j.event.Level;

public class ConfigLogger {
	private final Logger logger;
	private final Config config;

	public ConfigLogger(Logger logger, Config config) {
		this.logger = logger;
		this.config = config;
	}

	public void debug(String msg) {
		if (config.getLogLevel().toInt() <= Level.DEBUG.toInt()) {
			logger.debug(msg);
		}
	}

	public void debug(String format, Object... arguments) {
		if (config.getLogLevel().toInt() <= Level.DEBUG.toInt()) {
			logger.debug(format, arguments);
		}
	}

	public void debug(String msg, Throwable t) {
		if (config.getLogLevel().toInt() <= Level.DEBUG.toInt()) {
			logger.debug(msg, t);
		}
	}

	public void info(String msg) {
		if (config.getLogLevel().toInt() <= Level.INFO.toInt()) {
			logger.info(msg);
		}
	}

	public void info(String format, Object... arguments) {
		if (config.getLogLevel().toInt() <= Level.INFO.toInt()) {
			logger.info(format, arguments);
		}
	}

	public void info(String msg, Throwable t) {
		if (config.getLogLevel().toInt() <= Level.INFO.toInt()) {
			logger.info(msg, t);
		}
	}

	public void warn(String msg) {
		if (config.getLogLevel().toInt() <= Level.WARN.toInt()) {
			logger.warn(msg);
		}
	}

	public void warn(String format, Object... arguments) {
		if (config.getLogLevel().toInt() <= Level.WARN.toInt()) {
			logger.warn(format, arguments);
		}
	}

	public void warn(String msg, Throwable t) {
		if (config.getLogLevel().toInt() <= Level.WARN.toInt()) {
			logger.warn(msg, t);
		}
	}

	public void error(String msg) {
		if (config.getLogLevel().toInt() <= Level.ERROR.toInt()) {
			logger.error(msg);
		}
	}

	public void error(String format, Object... arguments) {
		if (config.getLogLevel().toInt() <= Level.ERROR.toInt()) {
			logger.error(format, arguments);
		}
	}

	public void error(String msg, Throwable t) {
		if (config.getLogLevel().toInt() <= Level.ERROR.toInt()) {
			logger.error(msg, t);
		}
	}
}
