package com.freitaseric.venus.intellij;

import com.intellij.ide.FileIconProvider;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.IconLoader;
import com.intellij.openapi.vfs.VirtualFile;
import javax.swing.Icon;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** The icon of {@code .venus} files. Their type comes from TextMate, which has a generic one. */
public final class VenusFileIcon implements FileIconProvider {
    private static final Icon ICON = IconLoader.getIcon("/icons/venus.svg", VenusFileIcon.class);

    @Override
    public @Nullable Icon getIcon(@NotNull VirtualFile file, int flags, @Nullable Project project) {
        return "venus".equals(file.getExtension()) ? ICON : null;
    }
}
