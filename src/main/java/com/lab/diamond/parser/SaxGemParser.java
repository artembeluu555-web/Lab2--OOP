package com.lab.diamond.parser;

import com.lab.diamond.model.DiamondFund;
import com.lab.diamond.model.Gem;
import com.lab.diamond.model.VisualParameters;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class SaxGemParser implements GemParser {
    private static final Logger LOGGER = Logger.getLogger(SaxGemParser.class.getName());

    @Override
    public DiamondFund parse(InputStream inputStream) {
        LOGGER.info("Запуск SAX-парсера");
        DiamondFund fund = new DiamondFund();

        try (InputStream input = inputStream) {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setXIncludeAware(false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            SAXParser parser = factory.newSAXParser();
            parser.parse(input, new GemHandler(fund));
            LOGGER.info("SAX-парсер прочитал камней: " + fund.getGems().size());
            return fund;
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Ошибка SAX-парсера", exception);
            throw new IllegalArgumentException("Не удалось прочитать XML с помощью SAX", exception);
        }
    }

    private static class GemHandler extends DefaultHandler {
        private final DiamondFund fund;
        private Gem currentGem;
        private VisualParameters currentParameters;
        private final StringBuilder text;

        GemHandler(DiamondFund fund) {
            this.fund = fund;
            text = new StringBuilder();
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            String name = getElementName(localName, qName);
            if ("Gem".equals(name) && attributes.getValue("id") != null) {
                currentGem = new Gem();
                currentGem.setId(attributes.getValue("id"));
                currentParameters = new VisualParameters();
            } else if (currentGem != null && "VisualParameters".equals(name)) {
                currentParameters = new VisualParameters();
            }
            text.setLength(0);
        }

        @Override
        public void characters(char[] buffer, int start, int length) {
            text.append(buffer, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String name = getElementName(localName, qName);
            if (currentGem == null) {
                return;
            }

            String value = text.toString().trim();
            if ("Name".equals(name)) {
                currentGem.setName(value);
            } else if ("Preciousness".equals(name)) {
                currentGem.setPreciousness(value);
            } else if ("Origin".equals(name)) {
                currentGem.setOrigin(value);
            } else if ("Color".equals(name)) {
                currentParameters.setColor(value);
            } else if ("Transparency".equals(name)) {
                currentParameters.setTransparency(Integer.parseInt(value));
            } else if ("Facets".equals(name)) {
                currentParameters.setFacets(Integer.parseInt(value));
            } else if ("VisualParameters".equals(name)) {
                currentGem.setVisualParameters(currentParameters);
            } else if ("Value".equals(name)) {
                currentGem.setValue(Double.parseDouble(value));
            } else if ("Gem".equals(name)) {
                fund.addGem(currentGem);
                currentGem = null;
                currentParameters = null;
            }
            text.setLength(0);
        }

        private String getElementName(String localName, String qName) {
            if (qName == null || qName.isEmpty()) {
                return localName;
            }
            return qName;
        }
    }
}