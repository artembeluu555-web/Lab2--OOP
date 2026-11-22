package com.lab.diamond.validation;

import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.SAXException;

public class XmlValidator {
    private static final Logger LOGGER = Logger.getLogger(XmlValidator.class.getName());

    public boolean validate(InputStream xmlInput, InputStream xsdInput) {
        LOGGER.info("Запуск перевірки XML за XSD-схемою");

        try (InputStream xml = xmlInput; InputStream xsd = xsdInput) {
            SchemaFactory factory =
                    SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            Schema schema = factory.newSchema(new StreamSource(xsd));
            Validator validator = schema.newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.validate(new StreamSource(xml));

            LOGGER.info("XML-документ успішно пройшов перевірку XSD");
            return true;
        } catch (SAXException exception) {
            LOGGER.log(Level.SEVERE, "XML-документ не відповідає XSD-схемі: "
                    + exception.getMessage());
            return false;
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Помилка під час валідації XML", exception);
            return false;
        }
    }
}