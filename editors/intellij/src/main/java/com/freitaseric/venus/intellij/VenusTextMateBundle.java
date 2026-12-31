package com.freitaseric.venus.intellij;

import com.intellij.openapi.application.PathManager;
import java.nio.file.Path;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.plugins.textmate.api.TextMateBundleProvider;

/** Registers {@code .venus} files and their colors. */
public final class VenusTextMateBundle implements TextMateBundleProvider {
    @Override
    public @NotNull List<PluginBundle> getBundles() {
        // The jar is in <plugin>/lib, and the bundle in <plugin>/textmate.
        Path jar = Path.of(PathManager.getJarPathForClass(VenusTextMateBundle.class));
        return List.of(new PluginBundle("Venus", jar.getParent().resolveSibling("textmate")));
    }
}
