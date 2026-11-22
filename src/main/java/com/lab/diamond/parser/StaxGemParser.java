package com.lab.diamond.parser;

import com.lab.diamond.model.DiamondFund;
import com.lab.diamond.model.Gem;
import com.lab.diamond.model.VisualParameters;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public class StaxGemParser implements GemParser {
    private static final Logger LOGGER = Logger.getLogger(StaxGemParser.class.getName());

    @Override
    public DiamondFund parse(InputStream inputStream) {
        LOGGER.info("Запуск StAX-парсера");
        DiamondFund fund = new DiamondFund();
        Gem currentGem = null;
        VisualParameters parameters = null;
        String currentElement = "";
        StringBuilder text = new StringBuilder();
        XMLStreamReader reader = null;

        try (InputStream input = inputStream) {
            XMLInputFactory factory = XMLInputFactory.newFactory();
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            factory.setProperty("javax.xml.stream.isSupportingExternalEntities", false);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");

            reader = factory.createXMLStreamReader(input);
            while (reader.hasNext()) {
                int event = reader.next();

                if (event == XMLStreamConstants.START_ELEMENT) {
                    currentElement = reader.getLocalName();
                    text.setLength(0);

                    if ("Gem".equals(currentElement) && reader.getAttributeValue(null, "id") != null) {
                        currentGem = new Gem();
                        currentGem.setId(reader.getAttributeValue(null, "id"));
                        parameters = new VisualParameters();
                        currentGem.setVisualParameters(parameters);
                    }
                } else if (event == XMLStreamConstants.CHARACTERS
                        && currentGem != null) {
                    text.append(reader.getText());
                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    String elementName = reader.getLocalName();
                    if (currentGem != null) {
                        String value = text.toString().trim();
                        if ("Name".equals(elementName)) {
                            currentGem.setName(value);
                        } else if ("Preciousness".equals(elementName)) {
                            currentGem.setPreciousness(value);
                        } else if ("Origin".equals(elementName)) {
                            currentGem.setOrigin(value);
                        } else if ("Color".equals(elementName)) {
                            parameters.setColor(value);
                        } else if ("Transparency".equals(elementName)) {
                            parameters.setTransparency(Integer.parseInt(value));
                        } else if ("Facets".equals(elementName)) {
                            parameters.setFacets(Integer.parseInt(value));
                        } else if ("Value".equals(elementName)) {
                            currentGem.setValue(Double.parseDouble(value));
                        } else if ("Gem".equals(elementName)) {
                            fund.addGem(currentGem);
                            currentGem = null;
                            parameters = null;
                        }
                    }
                    currentElement = "";
                    text.setLength(0);
                }
            }

            LOGGER.info("StAX-парсер прочитал камней: " + fund.getGems().size());
            return fund;
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Ошибка StAX-парсера", exception);
            throw new IllegalArgumentException("Не удалось прочитать XML с помощью StAX", exception);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (XMLStreamException exception) {
                    LOGGER.log(Level.WARNING, "Не удалось закрыть StAX reader", exception);
                }
            }
        }
    }
}
