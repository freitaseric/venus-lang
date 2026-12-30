# Syntax highlighting for Venus

Until Venus has its own extensions, editors that read TextMate grammars can use the one in [textmate](textmate). First,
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
