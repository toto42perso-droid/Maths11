package matheos.utils.texte;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.annotation.XmlRootElement;

/** Executed against the assembled fat JAR under Java 17 by the Windows workflow. */
public final class JaxbRuntimeSmokeMain {
    @XmlRootElement
    public static class SampleBean {
        public String value;
        public SampleBean() { }
    }

    private JaxbRuntimeSmokeMain() { }

    public static void main(String[] args) throws Exception {
        JAXBContext.newInstance(SampleBean.class);
        System.out.println("JAXB runtime OK");
    }
}
