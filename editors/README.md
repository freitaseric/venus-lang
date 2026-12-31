# Editor support for Venus

## IntelliJ IDEA plugin

The plugin in [intellij](intellij) colors `.venus` files and shows their errors while you type. It needs IntelliJ IDEA
2026.1.4 or newer with a subscription, and a `venus` command with `lsp` (0.4.5 or newer) in the `PATH`.

1. Build it, from the root of the repository. This needs JDK 25 and uses the IDE installed in
   `/Applications/IntelliJ IDEA.app` (for another one, add `-PideaPath=<folder>`):

   ```bash
   ./gradlew -p editors/intellij buildPlugin
   ```

2. In the IDE, open **Settings → Plugins**, click the gear, choose **Install Plugin from Disk...** and select the `.zip`
   in `editors/intellij/build/distributions`.
3. If you added the TextMate bundle by hand before, remove it.

## Syntax highlighting only

For other editors, and without the plugin, editors that read TextMate grammars can use the one in [textmate](textmate). First,
get the repository:

```bash
git clone https://github.com/freitaseric/venus-lang.git
```

## IntelliJ IDEA and other JetBrains IDEs

1. Open **Settings → Editor → TextMate Bundles**.
2. Click `+` and choose the `venus-lang/editors/textmate` folder.
3. Click **OK** and open a `.venus` file.

If the file has no colors, check in **Settings → Editor → File Types** that `*.venus` is not assigned to another type.
To update, run `git pull` in the repository, then uncheck and check the bundle.

## Visual Studio Code, Cursor, VSCodium and Windsurf

1. Open the command palette (`Ctrl+Shift+P`, or `Cmd+Shift+P` on macOS).
2. Run **Developer: Install Extension from Location...**.
3. Choose the `venus-lang/editors/textmate` folder.

Keep the folder where it is, because the editor reads it from there. To update, run `git pull` and restart the editor.

## Other editors

The grammar is in the JSON format. Sublime Text and TextMate need the XML one, and Neovim, Zed and Helix use
Tree-sitter grammars, so none of them can use it.
