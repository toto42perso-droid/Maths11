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

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import matheos.Configuration;

/** Displays the standard Windows Explorer-style profile open/save dialog. */
public final class WindowsProfileDialog {
    private static final Logger LOGGER = Logger.getLogger(WindowsProfileDialog.class.getName());
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private WindowsProfileDialog() { }

    public static File show(boolean save, File initialDirectory, String fileName, String title) {
        Path resultPath = null;
        try {
            String scriptPath = Configuration.getAdresseAbsolueFichier("scripts/profile-file-dialog.ps1");
            File script = new File(scriptPath);
            if(!script.isFile()) {throw new IOException("Le dialogue de fichiers Windows est introuvable : " + scriptPath);}
            resultPath = Files.createTempFile("maths11-dialog-", ".txt");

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
            command.add("-Mode");
            command.add(save ? "Save" : "Open");
            command.add("-InitialDirectory");
            command.add(initialDirectory == null ? "" : initialDirectory.getAbsolutePath());
            command.add("-FileName");
            command.add(fileName == null ? "" : fileName);
            command.add("-Title");
            command.add(title == null ? "Maths11" : title);
            command.add("-Filter");
            command.add(matheos.utils.managers.Traducteur.traduire("profile file filter"));
            command.add("-ResultPath");
            command.add(resultPath.toAbsolutePath().toString());

            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            StringBuilder output = new StringBuilder();
            try(BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), UTF8))) {
                String line;
                while((line = reader.readLine()) != null) {output.append(line).append('\n');}
            }
            int exitCode = process.waitFor();
            if(exitCode != 0) {
                throw new IOException("Le dialogue Windows s'est terminé avec le code " + exitCode + ": " + output.toString().trim());
            }
            String selected = new String(Files.readAllBytes(resultPath), UTF8);
            while(selected.endsWith("\r") || selected.endsWith("\n")) {selected = selected.substring(0, selected.length()-1);}
            return selected.isEmpty() ? null : new File(selected);
        } catch(InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("L'ouverture du dialogue Windows a été interrompue.", ex);
        } catch(IOException ex) {
            LOGGER.log(Level.SEVERE, "Impossible d'afficher le dialogue Windows de profil", ex);
            throw new IllegalStateException("Impossible d'ouvrir le dialogue Windows de fichiers. " + ex.getMessage(), ex);
        } finally {
            if(resultPath != null) {
                try {Files.deleteIfExists(resultPath);} catch(IOException ex) {
                    LOGGER.log(Level.FINE, "Impossible de supprimer le fichier temporaire " + resultPath, ex);
                }
            }
        }
    }
}
