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
