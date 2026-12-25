package nstarlike.eclipseplugin.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.viewers.IDecoration;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.ILightweightLabelDecorator;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Display;

/**
 * Colors resources whose names are listed in a data file.
 */
public class ResourceDecorator implements ILightweightLabelDecorator {
	public static final String RESOURCE_FILE_PROPERTY = "eclipseassistant.resources";
	public static final String RESOURCE_FILE_NAME = "resources.dat";

	private volatile Set<String> specifiedResources = Collections.emptySet();
	private volatile Color textColor;

	public ResourceDecorator() {
		textColor = new Color(Display.getDefault(), new RGB(255, 0, 0));
		reload();
	}

	@Override
	public void decorate(Object element, IDecoration decoration) {
		IResource resource = adaptToResource(element);
		if (resource != null && specifiedResources.contains(resource.getName())) {
			decoration.setForegroundColor(textColor);
		}
	}

	@Override
	public void dispose() {
		// Eclipse manages the system-provided red color.
		textColor = null;
	}

	@Override
	public boolean isLabelProperty(Object element, String property) {
		return true;
	}

	/**
	 * Reloads the resource names so users do not need to restart Eclipse.
	 */
	public void reload() {
		Set<String> names = new HashSet<>();
		Path dataFile = findResourceFile();
		if (dataFile != null) {
			try (Stream<String> lines = Files.lines(dataFile)) {
				lines.map(String::trim)
						.filter(line -> !line.isEmpty() && !line.startsWith("#"))
						.forEach(names::add);
			} catch (Exception ignored) {
				// An unavailable or unreadable data file simply has no decorations.
			}
		}
		specifiedResources = Collections.unmodifiableSet(names);
	}

	private IResource adaptToResource(Object element) {
		if (element instanceof IResource) {
			return (IResource) element;
		}
		if (element instanceof org.eclipse.core.runtime.IAdaptable) {
			Object adapter = ((org.eclipse.core.runtime.IAdaptable) element)
					.getAdapter(IResource.class);
			if (adapter instanceof IResource) {
				return (IResource) adapter;
			}
		}
		return null;
	}

	private Path findResourceFile() {
		String configured = System.getProperty(RESOURCE_FILE_PROPERTY);
		if (configured != null && !configured.trim().isEmpty()) {
			Path configuredPath = Paths.get(configured.trim());
			if (Files.isRegularFile(configuredPath)) {
				return configuredPath;
			}
		}

		Path workspaceFile = findWorkspaceFile();
		if (workspaceFile != null && Files.isRegularFile(workspaceFile)) {
			return workspaceFile;
		}

		Path workingDirectoryFile = Paths.get(RESOURCE_FILE_NAME).toAbsolutePath();
		if (Files.isRegularFile(workingDirectoryFile)) {
			return workingDirectoryFile;
		}

		Path stateFile = findStateFile();
		if (stateFile != null && Files.isRegularFile(stateFile)) {
			return stateFile;
		}
		return null;
	}

	private Path findWorkspaceFile() {
		try {
			org.eclipse.core.runtime.IPath workspaceLocation =
					ResourcesPlugin.getWorkspace().getRoot().getLocation();
			if (workspaceLocation != null) {
				return workspaceLocation.append(RESOURCE_FILE_NAME).toFile().toPath();
			}
		} catch (RuntimeException ignored) {
			// ResourcesPlugin may not be initialized outside Eclipse.
		}
		return null;
	}

	private Path findStateFile() {
		try {
			org.osgi.framework.Bundle bundle = Platform.getBundle("EclipseAssistant");
			if (bundle != null) {
				return Platform.getStateLocation(bundle)
						.append(RESOURCE_FILE_NAME).toFile().toPath();
			}
		} catch (RuntimeException ignored) {
			// State location is optional and is used only when Eclipse is running.
		}
		return null;
	}

	@Override
	public void addListener(ILabelProviderListener arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void removeListener(ILabelProviderListener arg0) {
		// TODO Auto-generated method stub
		
	}
}
