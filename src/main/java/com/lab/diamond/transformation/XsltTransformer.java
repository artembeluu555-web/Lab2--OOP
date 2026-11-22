package com.lab.diamond.transformation;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.XMLConstants;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

public class XsltTransformer {
    private static final Logger LOGGER = Logger.getLogger(XsltTransformer.class.getName());

    public void transform(InputStream xmlInput, InputStream xslInput, OutputStream outputStream) {
        LOGGER.info("Запуск XSL-перетворення");

        try {
            TransformerFactory factory = TransformerFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

            Transformer transformer = factory.newTransformer(new StreamSource(xslInput));
            transformer.transform(new StreamSource(xmlInput), new StreamResult(outputStream));
            LOGGER.info("XSL-перетворення успішно завершено");
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Помилка XSL-перетворення", exception);
            throw new IllegalArgumentException("Не вдалося виконати XSL-перетворення", exception);
        }
    }
}