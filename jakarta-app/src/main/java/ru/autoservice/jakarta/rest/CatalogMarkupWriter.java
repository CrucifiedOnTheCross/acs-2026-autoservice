package ru.autoservice.jakarta.rest;

import jakarta.servlet.ServletContext;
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
import jakarta.xml.bind.util.JAXBSource;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import javax.xml.XMLConstants;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import ru.autoservice.domain.CarData;
import ru.autoservice.domain.RepairData;

@Provider
@Produces({MediaType.APPLICATION_XML, "text/html;charset=UTF-8"})
public class CatalogMarkupWriter implements MessageBodyWriter<Object> {
    private final JAXBContext context;
    private final Templates stylesheet;

    @Context
    private HttpServletRequest request;

    public CatalogMarkupWriter(@Context ServletContext servletContext) {
        try (var source = servletContext.getResourceAsStream("/catalog.xsl")) {
            if (source == null) {
                throw new IllegalStateException("Missing catalog.xsl");
            }
            context = JAXBContext.newInstance(CarData.class, RepairData.class, CarList.class,
                                              RepairList.class, ApiError.class);
            TransformerFactory factory = TransformerFactory.newDefaultInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
            stylesheet = factory.newTemplates(new StreamSource(source));
        } catch (JAXBException | TransformerException | IOException ex) {
            throw new IllegalStateException("Cannot initialize catalog representations", ex);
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
            if (mediaType.isCompatible(MediaType.TEXT_HTML_TYPE)) {
                stylesheet.newTransformer().transform(new JAXBSource(context, value), new StreamResult(stream));
                return;
            }
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
            String prefix = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<?xml-stylesheet type=\"text/xsl\" href=\"" + request.getContextPath() + "/catalog.xsl\"?>\n";
            stream.write(prefix.getBytes(StandardCharsets.UTF_8));
            marshaller.marshal(value, stream);
        } catch (JAXBException | TransformerException ex) {
            throw new IOException("Cannot write the catalog representation", ex);
        }
    }
}
