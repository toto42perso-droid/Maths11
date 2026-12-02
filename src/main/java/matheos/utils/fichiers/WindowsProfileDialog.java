/*
 * Copyright (C) 2026 Les contributeurs de Maths11
 * https://github.com/toto42perso-droid/Maths11
 *
 * This file is part of Maths11, a derivative work of MathEOS
 * (Copyright 2011-2015 François Billioud and Guillaume Varoquaux,
 * original idea by Ludovic Faubourg and Frédéric Marinoni).
 *
 * Maths11 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Maths11 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Maths11. If not, see <http://www.gnu.org/licenses/>.
 *
 * The additional terms of MathEOS (section 7 of the GNU GPL version 3,
 * reproduced in LICENSE.TXT and LICENSE_FR.TXT) apply to Maths11.
 */
package matheos.utils.fichiers;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import matheos.Configuration;

/** Displays the standard Windows Explorer-style profile open/save dialog. */
public final class WindowsProfileDialog {
    private static final Logger LOGGER = Logger.getLogger(WindowsProfileDialog.class.getName());
    private static final Charset UTF8 = Charset.forName("UTF-8");
    /** Script that shows the dialog, relative to the Maths11 folder. */
    public static final String SCRIPT = "scripts/profile-file-dialog.ps1";

    private WindowsProfileDialog() { }

    /**
     * Shows the dialog and returns the chosen file, or null if the user cancelled.
     * @throws IllegalStateException if the dialog could not be shown: the caller then falls back to its own dialog
     */
    public static File show(boolean save, File initialDirectory, String fileName, String title) {
        File resultFile = null;
        try {
            String scriptPath = Configuration.getAdresseAbsolueFichier(SCRIPT);
            File script = new File(scriptPath);
            if(!script.isFile()) {throw new IOException("Le dialogue de fichiers Windows est introuvable : " + scriptPath);}
            resultFile = Files.createTempFile("maths11-dialog-", ".txt").toFile();
            String filter = matheos.utils.managers.Traducteur.traduire("profile file filter");
            run(command(script, save, initialDirectory, fileName, title, filter, resultFile, false));
            String selected = readResult(resultFile);
            return selected.isEmpty() ? null : new File(selected);
        } catch(InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("L'ouverture du dialogue Windows a été interrompue.", ex);
        } catch(IOException | RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Impossible d'afficher le dialogue Windows de profil", ex);
            throw new IllegalStateException("Impossible d'ouvrir le dialogue Windows de fichiers. " + ex.getMessage(), ex);
        } finally {
            if(resultFile != null && resultFile.exists() && !resultFile.delete()) {
                LOGGER.log(Level.FINE, "Impossible de supprimer le fichier temporaire {0}", resultFile);
            }
        }
    }

    /**
     * Command line that runs the script. A parameter without value is left out: Windows PowerShell rejects
     * an empty argument, and the script has a default for every parameter except the mode and the result file.
     * @param checkOnly prepare the dialog and write its settings to the result file without showing it (automatic checks)
     */
    static List<String> command(File script, boolean save, File initialDirectory, String fileName, String title,
            String filter, File resultFile, boolean checkOnly) {
        List<String> command = new ArrayList<>();
        command.add("powershell.exe");
        command.add("-NoLogo");
        command.add("-NoProfile");
        command.add("-STA");
        command.add("-ExecutionPolicy");
        command.add("Bypass");
        command.add("-WindowStyle");
        command.add("Hidden");
        command.add("-File");
        command.add(script.getAbsolutePath());
        addParameter(command, "-Mode", save ? "Save" : "Open");
        addParameter(command, "-InitialDirectory", initialDirectory == null ? null : initialDirectory.getAbsolutePath());
        addParameter(command, "-FileName", fileName);
        addParameter(command, "-Title", title);
        addParameter(command, "-Filter", filter);
        addParameter(command, "-ResultPath", resultFile.getAbsolutePath());
        if(checkOnly) {command.add("-CheckOnly");}
        return command;
    }

    private static void addParameter(List<String> command, String name, String value) {
        if(value == null || value.trim().isEmpty()) {return;}
        command.add(name);
        command.add(value);
    }

    /** Runs the command, waits for its end and returns what it printed. */
    static String run(List<String> command) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        process.getOutputStream().close();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try(InputStream in = process.getInputStream()) {
            byte[] buffer = new byte[4096];
            int length;
            while((length = in.read(buffer)) != -1) {bytes.write(buffer, 0, length);}
        }
        int exitCode = process.waitFor();
        String output = decode(bytes.toByteArray()).trim();
        if(exitCode != 0) {
            throw new IOException("Le dialogue Windows s'est terminé avec le code " + exitCode + ": " + output);
        }
        return output;
    }

    /** Text written by the script in its result file, without the final line break. */
    static String readResult(File resultFile) throws IOException {
        String text = new String(Files.readAllBytes(resultFile.toPath()), UTF8);
        if(text.startsWith("\uFEFF")) {text = text.substring(1);}
        while(text.endsWith("\r") || text.endsWith("\n")) {text = text.substring(0, text.length()-1);}
        return text;
    }

    /**
     * Messages of Windows PowerShell arrive in the code page of the console, not in UTF-8:
     * read them as UTF-8 when they are valid UTF-8, as western European console text otherwise.
     */
    static String decode(byte[] bytes) {
        try {
            return UTF8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
        } catch(CharacterCodingException ex) {
            for(String name : new String[] {"IBM850", "windows-1252"}) {
                try {
                    if(Charset.isSupported(name)) {return new String(bytes, Charset.forName(name));}
                } catch(RuntimeException ignored) {
                    // jeu de caractères indisponible dans ce runtime : essayer le suivant
                }
            }
            return new String(bytes, UTF8);
        }
    }
}
