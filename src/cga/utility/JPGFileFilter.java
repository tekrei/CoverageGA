package cga.utility;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Locale;

public class JPGFileFilter implements FilenameFilter {
	@Override
	public boolean accept(final File file, final String name) {
		if (name == null) {
			return false;
		}
		final String lower = name.toLowerCase(Locale.ROOT);
		return lower.endsWith(".jpg") || lower.endsWith(".jpeg");
	}
}
