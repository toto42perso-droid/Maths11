package matheos.utils.managers;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ApplicationIconAssetTest {
    @Test
    public void simplifiedIconHasTransparentCornersAtEveryWindowSize() throws Exception {
        int[] sizes = {16, 24, 32, 48, 64, 128, 256};
        for(int size : sizes) {
            BufferedImage image = ImageIO.read(new File("images/icons/maths11-" + size + ".png"));
            assertNotNull("Icon image should be readable at " + size + "px", image);
            assertEquals(size, image.getWidth());
            assertEquals(size, image.getHeight());
            assertTrue("The icon should keep rounded transparent corners", (image.getRGB(0, 0) >>> 24) < 255);
            assertTrue("The disc center should remain visible", (image.getRGB(size / 2, size / 2) >>> 24) > 0);
        }
    }
}
