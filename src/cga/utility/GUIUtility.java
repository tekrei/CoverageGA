package cga.utility;

import java.io.File;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public class GUIUtility {
	private static JFileChooser jfc;

	private static synchronized JFileChooser getFileChooser() {
		if (jfc == null) {
			final File resourcesDir = new File("resources");
			jfc = new JFileChooser(resourcesDir.isDirectory() ? resourcesDir : new File("."));
		}
		return jfc;
	}

	public static File selectFile(final String extension) {
		final JFileChooser chooser = getFileChooser();
		chooser.resetChoosableFileFilters();
		if (extension != null && !extension.isBlank()) {
			final String desc = extension.toUpperCase(Locale.ROOT) + " Files (*." + extension + ")";
			chooser.setFileFilter(new FileNameExtensionFilter(desc, extension));
		}
		if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
			return chooser.getSelectedFile();
		}
		return null;
	}
}
