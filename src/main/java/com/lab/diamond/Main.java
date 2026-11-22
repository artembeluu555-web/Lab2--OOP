package com.lab.diamond;

import com.lab.diamond.model.DiamondFund;
import com.lab.diamond.model.Gem;
import com.lab.diamond.parser.DomGemParser;
import com.lab.diamond.parser.GemParser;
import com.lab.diamond.parser.SaxGemParser;
import com.lab.diamond.parser.StaxGemParser;
import com.lab.diamond.transformation.XsltTransformer;
import com.lab.diamond.validation.XmlValidator;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        LOGGER.info("Запуск демонстраційної програми «Алмазний фонд»");

        XmlValidator validator = new XmlValidator();
        if (!validator.validate(getResource("gems.xml"), getResource("gems.xsd"))) {
            LOGGER.severe("Програму зупинено: XML не пройшов XSD-валідацію");
            return;
        }

        GemParser saxParser = new SaxGemParser();
        GemParser domParser = new DomGemParser();
        GemParser staxParser = new StaxGemParser();

        DiamondFund saxFund = saxParser.parse(getResource("gems.xml"));
        DiamondFund domFund = domParser.parse(getResource("gems.xml"));
        DiamondFund staxFund = staxParser.parse(getResource("gems.xml"));

        LOGGER.info("Кількість каменів: SAX=" + saxFund.getGems().size()
                + ", DOM=" + domFund.getGems().size()
                + ", StAX=" + staxFund.getGems().size());
        if (!haveSameGems(saxFund, domFund) || !haveSameGems(saxFund, staxFund)) {
            LOGGER.warning("Парсери повернули різні дані");
        }

        DiamondFund fund = saxFund;
        fund.sortByValue();
        LOGGER.info("Камені після сортування за вагою:");
        for (Gem gem : fund.getGems()) {
            LOGGER.info("- " + gem.getName() + ", " + gem.getValue() + " карат");
        }

        fund.sortByTransparency();
        LOGGER.info("Камені з прозорістю 80–95%:");
        for (Gem gem : fund.findByTransparencyRange(80, 95)) {
            LOGGER.info("- " + gem.getName() + ", "
                    + gem.getVisualParameters().getTransparency() + "%");
        }

        transformXml();
        LOGGER.info("Роботу програми завершено");
    }

    private static boolean haveSameGems(DiamondFund firstFund, DiamondFund secondFund) {
        if (firstFund.getGems().size() != secondFund.getGems().size()) {
            return false;
        }

        for (int i = 0; i < firstFund.getGems().size(); i++) {
            Gem first = firstFund.getGems().get(i);
            Gem second = secondFund.getGems().get(i);
            if (!first.getId().equals(second.getId())
                    || !first.getName().equals(second.getName())
                    || !first.getPreciousness().equals(second.getPreciousness())
                    || !first.getOrigin().equals(second.getOrigin())
                    || !first.getVisualParameters().getColor()
                            .equals(second.getVisualParameters().getColor())
                    || first.getVisualParameters().getTransparency()
                            != second.getVisualParameters().getTransparency()
                    || first.getVisualParameters().getFacets()
                            != second.getVisualParameters().getFacets()
                    || Double.compare(first.getValue(), second.getValue()) != 0) {
                return false;
            }
        }
        return true;
    }

    private static void transformXml() {
        Path outputPath = Path.of("target", "gems-transformed.xml");
        try {
            Files.createDirectories(outputPath.getParent());
            try (InputStream xmlInput = getResource("gems.xml");
                 InputStream xslInput = getResource("gems.xsl");
                 OutputStream output = Files.newOutputStream(outputPath)) {
                new XsltTransformer().transform(xmlInput, xslInput, output);
            }
            LOGGER.info("Результат XSL-перетворення створено: " + outputPath);
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Не вдалося створити результат XSL-перетворення", exception);
        }
    }

    private static InputStream getResource(String name) {
        InputStream input = Main.class.getClassLoader().getResourceAsStream(name);
        if (input == null) {
            LOGGER.severe("Ресурс не знайдено: " + name);
            throw new IllegalArgumentException("Ресурс не знайдено: " + name);
        }
        return input;
    }
}