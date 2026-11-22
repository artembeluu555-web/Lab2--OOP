package com.lab.diamond.parser;

import com.lab.diamond.model.DiamondFund;
import com.lab.diamond.model.Gem;
import com.lab.diamond.model.VisualParameters;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class DomGemParser implements GemParser {
    private static final Logger LOGGER = Logger.getLogger(DomGemParser.class.getName());

    @Override
    public DiamondFund parse(InputStream inputStream) {
        LOGGER.info("Запуск DOM-парсера");
        DiamondFund fund = new DiamondFund();

        try (InputStream input = inputStream) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(input);
            NodeList gemNodes = document.getDocumentElement().getElementsByTagName("Gem");

            for (int i = 0; i < gemNodes.getLength(); i++) {
                Element gemElement = (Element) gemNodes.item(i);
                if (!gemElement.hasAttribute("id")) {
                    continue;
                }

                Element parametersElement =
                        (Element) gemElement.getElementsByTagName("VisualParameters").item(0);
                VisualParameters parameters = new VisualParameters(
                        XmlText.getChildText(parametersElement, "Color"),
                        Integer.parseInt(XmlText.getChildText(parametersElement, "Transparency")),
                        Integer.parseInt(XmlText.getChildText(parametersElement, "Facets")));

                Gem gem = new Gem(
                        gemElement.getAttribute("id"),
                        XmlText.getChildText(gemElement, "Name"),
                        XmlText.getChildText(gemElement, "Preciousness"),
                        XmlText.getChildText(gemElement, "Origin"),
                        parameters,
                        Double.parseDouble(XmlText.getChildText(gemElement, "Value")));
                fund.addGem(gem);
            }

            LOGGER.info("DOM-парсер прочитал камней: " + fund.getGems().size());
            return fund;
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Ошибка DOM-парсера", exception);
            throw new IllegalArgumentException("Не удалось прочитать XML с помощью DOM", exception);
        }
    }
}