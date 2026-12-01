package matheos.sauvegarde;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class DataCahierTest {
    @Test
    public void reordersAndRemovesChaptersWithoutBreakingCurrentIndex() {
        DataCahier cahier = new DataCahier();
        cahier.addChapitre("A", new DataTexte("A"));
        cahier.addChapitre("B", new DataTexte("B"));
        cahier.addChapitre("C", new DataTexte("C"));
        cahier.setIndexCourant(1);
        cahier.moveChapitre(1, 2);
        assertEquals("A", cahier.getTitre(0));
        assertEquals("C", cahier.getTitre(1));
        assertEquals("B", cahier.getTitre(2));
        assertEquals(2, cahier.getIndexCourant());
        cahier.removeChapitre(0);
        assertEquals("C", cahier.getTitre(0));
        assertEquals("B", cahier.getTitre(1));
        assertEquals(1, cahier.getIndexCourant());
    }

    @Test
    public void removingLastChapterResetsCurrentIndex() {
        DataCahier cahier = new DataCahier();
        cahier.addChapitre("A", new DataTexte("A"));
        cahier.removeChapitre(0);
        assertEquals(0, cahier.nbChapitres());
        assertEquals(-1, cahier.getIndexCourant());
    }
}
