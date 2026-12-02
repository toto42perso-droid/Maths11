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

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Windows CI check of the profile file dialog: runs the real script with Windows PowerShell exactly as Maths11
 * does (same command line, same process launch), in its check mode that prepares the dialog without showing it.
 * Argument: path of scripts/profile-file-dialog.ps1 in the portable folder.
 */
public final class WindowsProfileDialogSmokeMain {
    private WindowsProfileDialogSmokeMain() { }

    public static void main(String[] args) throws Exception {
        File script = new File(args[0]);
        if(!script.isFile()) {throw new IllegalStateException("Script not found: " + script);}
        File folder = new File(System.getProperty("java.io.tmpdir"), "Maths11 d\u00e9mo " + System.nanoTime()).getCanonicalFile();
        if(!folder.mkdirs()) {throw new IllegalStateException("Cannot create " + folder);}
        String filter = "Profils Maths11 et MathEOS (*.mts;*.bmc)|*.mts;*.bmc";
        String title = "Ouvrir un profil Maths11 \u2013 \u00e9l\u00e8ve";
        try {
            // "Changer d'utilisateur": no file name. This is the call that used to fail.
            check(script, false, folder, null, title, filter, "Open", title, "", folder.getAbsolutePath(), filter);
            check(script, false, folder, "", title, filter, "Open", title, "", folder.getAbsolutePath(), filter);
            // No folder, no title, no filter: the script falls back on its own values.
            check(script, false, null, null, null, null, "Open", "Maths11", "", "", "Maths11 (*.mts;*.bmc)|*.mts;*.bmc");
            // A folder that no longer exists is ignored.
            check(script, false, new File(folder, "absent"), null, title, filter, "Open", title, "", "", filter);
            // "Nouvel utilisateur": proposed file name with a space and an accent.
            String name = "Durand_Zo\u00e9 Lou_5A.mts";
            check(script, true, folder, name, "Enregistrer un profil Maths11", filter,
                    "Save", "Enregistrer un profil Maths11", name, folder.getAbsolutePath(), filter);
        } finally {
            folder.delete();
        }
        System.out.println("Windows profile dialog OK");
    }

    private static void check(File script, boolean save, File directory, String fileName, String title, String filter,
            String... expected) throws Exception {
        File result = File.createTempFile("maths11-dialog-check-", ".txt");
        try {
            List<String> command = WindowsProfileDialog.command(script, save, directory, fileName, title, filter, result, true);
            String output = WindowsProfileDialog.run(command);
            String[] settings = WindowsProfileDialog.readResult(result).split("\n", -1);
            if(settings.length != expected.length) {
                throw new AssertionError("Unexpected settings " + Arrays.toString(settings) + " (output: " + output + ")");
            }
            for(int i = 0; i < expected.length; i++) {
                if(!expected[i].equals(settings[i])) {
                    throw new AssertionError("Setting " + i + ": expected <" + expected[i] + "> but the dialog has <" + settings[i]
                            + "> for " + command);
                }
            }
            System.out.println((save ? "Save" : "Open") + " dialog prepared: " + Arrays.toString(settings));
        } finally {
            result.delete();
        }
    }
}
