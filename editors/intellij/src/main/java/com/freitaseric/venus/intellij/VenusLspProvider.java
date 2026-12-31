package com.freitaseric.venus.intellij;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.LspIntegrationProvider;
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor;
import org.jetbrains.annotations.NotNull;

/** Starts {@code venus lsp} when a {@code .venus} file is opened. */
public final class VenusLspProvider implements LspIntegrationProvider {
    @Override
    public void fileOpened(@NotNull Project project, @NotNull VirtualFile file, @NotNull LspClientStarter starter) {
        if (isVenus(file)) starter.ensureClientStarted(new Descriptor(project));
    }

    private static boolean isVenus(VirtualFile file) {
        return "venus".equals(file.getExtension());
    }

    private static final class Descriptor extends ProjectWideLspClientDescriptor {
        Descriptor(Project project) {
            super(project, "Venus");
        }

        @Override
        public boolean isSupportedFile(@NotNull VirtualFile file) {
            return isVenus(file);
        }

        @Override
        public @NotNull GeneralCommandLine createCommandLine() {
            return new GeneralCommandLine("venus", "lsp");
        }
    }
}
