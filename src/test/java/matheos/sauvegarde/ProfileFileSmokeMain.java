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
package matheos.sauvegarde;

import java.io.File;
import matheos.utils.fichiers.Adresse;

/** Windows CI smoke test for profile creation/import on the assembled jar. */
public final class ProfileFileSmokeMain {
    private ProfileFileSmokeMain() { }

    public static void main(String[] args) throws Exception {
        File folder = new File(System.getProperty("java.io.tmpdir"), "maths11-profile-smoke-" + System.nanoTime());
        if (!folder.mkdirs()) throw new IllegalStateException("Cannot create smoke-test directory: " + folder);
        File file = new File(folder, "test.MTS");
        DataProfil profile = new DataProfil("Test", "Portable", 0, "francais", "default", "A");
        profile.setCahier("notebook", new DataCahier());
        profile.setAdresseProfil(file.getAbsolutePath());
        if (!profile.sauvegarder()) throw new AssertionError("Profile save failed");
        DataProfil replacement = new DataProfil("Overwrite", "Check", 0, "francais", "default", "B");
        replacement.setAdresseProfil(file.getAbsolutePath());
        if (!replacement.sauvegarder()) throw new AssertionError("Replacing an existing profile failed");
        Object restored = new Adresse(file).chargement();
        if (!(restored instanceof DataProfil)) throw new AssertionError("Profile reload failed: " + restored);
        DataProfil loaded = (DataProfil) restored;
        if (!"Overwrite".equals(loaded.getNom()) || !"Check".equals(loaded.getPrenom())) {
            throw new AssertionError("Profile data did not survive save/import");
        }
        System.out.println("Profile save/import OK");
    }
}
