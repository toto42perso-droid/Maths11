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
