package no.nav.modig.core.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

import javax.security.auth.Subject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class SubjectHandler {
    public static final String SUBJECTHANDLER_KEY = "no.nav.modig.core.context.subjectHandlerImplementationClass";
    private static final Logger logger = LoggerFactory.getLogger(SubjectHandler.class);

    public static SubjectHandler getSubjectHandler() {

        String subjectHandlerImplementationClass = resolveProperty(SUBJECTHANDLER_KEY);

        if (subjectHandlerImplementationClass == null) {
            throw new RuntimeException("Kunne ikke sette subjectHandlerImplementationClass. Om du kjører i jetty og test " +
                    "må du konfigurere opp en System property med key no.nav.modig.core.context.subjectHandlerImplementationClass. " +
                    "Dette kan gjøres på følgende måte: " +
                    "System.setProperty(\"no.nav.modig.core.context.subjectHandlerImplementationClass\", ThreadLocalSubjectHandler.class.getName());");
        }

        try {
            Class<?> clazz = Class.forName(subjectHandlerImplementationClass);
            return (SubjectHandler) clazz.newInstance();
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException("Could not configure platform dependent subject handler", e);
        }
    }

    public abstract Subject getSubject();

    public Element getSAMLAssertion() {
        if (!hasSubject()) {
            return null;
        }

        if (getSubject() != null) {
            SAMLAssertionCredential credential = getTheOnlyOneInSet(getSubject().getPublicCredentials(SAMLAssertionCredential.class));
            if (credential != null) {
                return credential.getElement();
            }
        }
        return null;
    }

    public List<Element> getAllSAMLAssertions() {
        List<Element> list = new ArrayList<Element>();

        for (SAMLAssertionCredential credential : getSubject().getPublicCredentials(SAMLAssertionCredential.class)) {
            list.add(credential.getElement());
        }
        return list;
    }

    /**
     * Todo: Denne skal fjernes når vi slutter å self-signe sertifikater.
     */
    public void setSAMLAssertion(Element element) {
        if (!hasSubject()) {
            return;
        }
        //fjerne gamle SAMLAssertionCredentials (som er utløpt)
        getSubject().getPublicCredentials().removeAll(getSubject().getPublicCredentials(SAMLAssertionCredential.class));
        getSubject().getPublicCredentials().add(new SAMLAssertionCredential(element));
    }

    private <T> T getTheOnlyOneInSet(Set<T> set) {
        if (set.isEmpty()) {
            return null;
        }

        T first = set.iterator().next();
        if (set.size() == 1) {
            return first;
        }

        logger.error("expected 1 (or zero) items, got "+set.size()+", listing them:");
        for(T item : set){
        	logger.error(item.toString());
        }
        throw new IllegalStateException("To many (" + set.size() + ") " + first.getClass().getName() + ". Should be either 1 (logged in) og 0 (not logged in)");
    }

    private static String resolveProperty(String key) {
        String value = System.getProperty(key);
        if (value != null) {
            logger.debug("Setting " + key + "={} from System.properties", value);
        }
        return value;
    }

    private Boolean hasSubject() {
        return getSubject() != null;
    }
}
