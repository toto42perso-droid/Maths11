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
import java.nio.file.Files;
import matheos.utils.fichiers.Adresse;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DataProfilFileTest {
    @Test
    public void savesAndReimportsProfileFile() throws Exception {
        File folder = Files.createTempDirectory("maths11-profile-").toFile();
        File file = new File(folder, "eleve_test.mts");
        DataProfil profile = new DataProfil("Test", "Élève", 0, "francais", "default", "A");
        profile.setCahier("notebook", new DataCahier());
        profile.setAdresseProfil(file.getAbsolutePath());

        assertTrue("The profile should be saved", profile.sauvegarder());
        assertTrue("The profile file should exist and not be empty", file.isFile() && file.length() > 0);

        DataProfil replacement = new DataProfil("Second", "Profil", 0, "francais", "default", "B");
        replacement.setCahier("notebook", new DataCahier());
        replacement.setAdresseProfil(file.getAbsolutePath());
        assertTrue("An existing profile should be replaceable", replacement.sauvegarder());

        Object loaded = new Adresse(file).chargement();
        assertNotNull("The saved profile should be readable", loaded);
        assertTrue("The file should load as a profile", loaded instanceof DataProfil);
        DataProfil restored = (DataProfil) loaded;
        assertEquals("Second", restored.getNom());
        assertEquals("Profil", restored.getPrenom());
        assertEquals("B", restored.getClasseID());
        assertEquals(0, restored.getCahier("notebook").nbChapitres());
    }

    @Test
    public void profileExtensionAcceptsWindowsCaseVariants() {
        assertTrue(Adresse.isMathEOSFileName("student.MTS"));
        assertTrue(Adresse.isMathEOSFileName("student.BMC"));
        assertFalse(Adresse.isMathEOSFileName("student.txt"));
    }
}
