package no.nav.ezbrev.consumer.metaforce;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.exception.MetaforceException;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.slf4j.MDC;
import org.springframework.util.ReflectionUtils;
import se.metaforce.services.MWGetInfoAndFontsResponse;

import javax.xml.namespace.QName;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Interceptor that throws exceptions if a message is not ok.
 * Simplifies routes consuming metaforce.
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
public class MetaforceErrorInterceptor extends AbstractPhaseInterceptor<Message> {


    public MetaforceErrorInterceptor() {
        super(Phase.POST_LOGICAL);
    }

    @Override
    public void handleMessage(Message message) throws Fault {

        List content = message.getContent(List.class);
        Object response = content.get(0);
        try {
            if (response instanceof MWGetInfoAndFontsResponse) {
                response = ((MWGetInfoAndFontsResponse) response).getMWGetInfoAndFontsResult();
            }
            Method isOKMethod = ReflectionUtils.findMethod(response.getClass(), "isIsOK");
            if (isOKMethod == null || (Boolean) isOKMethod.invoke(response)) {
                return;
            }
            Method errorDescMethod = ReflectionUtils.findMethod(response.getClass(), "getErrorDescription");
            String error = (String) errorDescMethod.invoke(response);
            String operation = ((QName) message.get(Message.WSDL_OPERATION)).getLocalPart();
            String service = ((QName) message.get(Message.WSDL_PORT)).getLocalPart();
            throw new MetaforceException(operation, "(" + service + "): " + error);
        } catch (IllegalAccessException | InvocationTargetException e) {
            log.warn(String.format("Feilet med fielmelding:%s",e.getMessage()));
            throw new RuntimeException(String.format("Feilet med fielmelding:%s",e.getMessage()));
        }
    }
}
