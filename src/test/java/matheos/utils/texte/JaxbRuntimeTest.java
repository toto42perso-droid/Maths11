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
package matheos.utils.texte;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.annotation.XmlRootElement;
import org.junit.Test;

/** Guards against the Java 11+ removal of JAXB from the JDK runtime. */
public class JaxbRuntimeTest {
    @XmlRootElement
    public static class SampleBean {
        public String value;
        public SampleBean() { }
    }

    @Test
    public void jaxbApiAndProviderAreAvailable() throws Exception {
        JAXBContext context = JAXBContext.newInstance(SampleBean.class);
        if (context == null) throw new AssertionError("JAXB provider did not initialize");
    }
}
