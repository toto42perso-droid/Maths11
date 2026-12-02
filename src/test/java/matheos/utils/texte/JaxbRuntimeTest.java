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
