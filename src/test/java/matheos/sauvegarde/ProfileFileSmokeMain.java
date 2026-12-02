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
