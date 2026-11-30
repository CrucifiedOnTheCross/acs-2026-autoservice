package ru.autoservice.jakarta.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.MessageBodyWriter;
import jakarta.ws.rs.ext.Provider;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import ru.autoservice.domain.CarData;
import ru.autoservice.domain.RepairData;

@Provider
@Produces(MediaType.APPLICATION_XML)
public class StyledXmlWriter implements MessageBodyWriter<Object> {
    private final JAXBContext context;

    @Context
    private HttpServletRequest request;

    public StyledXmlWriter() {
        try {
            context = JAXBContext.newInstance(CarData.class, RepairData.class, CarList.class,
                                              RepairList.class, ApiError.class);
        } catch (JAXBException ex) {
            throw new IllegalStateException("Cannot initialize JAXB", ex);
        }
    }

    @Override
    public boolean isWriteable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return type.isAnnotationPresent(XmlRootElement.class);
    }

    @Override
    public void writeTo(Object value, Class<?> type, Type genericType, Annotation[] annotations,
                        MediaType mediaType, MultivaluedMap<String, Object> headers, OutputStream stream)
            throws IOException, WebApplicationException {
        try {
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
            String prefix = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<?xml-stylesheet type=\"text/xsl\" href=\"" + request.getContextPath() + "/catalog.xsl\"?>\n";
            stream.write(prefix.getBytes(StandardCharsets.UTF_8));
            marshaller.marshal(value, stream);
        } catch (JAXBException ex) {
            throw new IOException("Cannot serialize the XML response", ex);
        }
    }
}
