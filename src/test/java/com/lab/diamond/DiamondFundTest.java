package com.lab.diamond;

import com.lab.diamond.model.DiamondFund;
import com.lab.diamond.model.Gem;
import com.lab.diamond.model.VisualParameters;
import com.lab.diamond.parser.DomGemParser;
import com.lab.diamond.parser.SaxGemParser;
import com.lab.diamond.parser.StaxGemParser;
import com.lab.diamond.transformation.XsltTransformer;
import com.lab.diamond.validation.XmlValidator;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DiamondFundTest {
    @Test
    public void shouldCreateGem() {
        VisualParameters parameters = new VisualParameters("зелений", 82, 8);
        Gem gem = new Gem("G100", "Смарагд", "precious", "Колумбія",
                parameters, 8.4);

        assertEquals("G100", gem.getId());
        assertEquals("Смарагд", gem.getName());
        assertEquals("precious", gem.getPreciousness());
        assertEquals("Колумбія", gem.getOrigin());
        assertEquals("зелений", gem.getVisualParameters().getColor());
        assertEquals(82, gem.getVisualParameters().getTransparency());
        assertEquals(8, gem.getVisualParameters().getFacets());
        assertEquals(8.4, gem.getValue(), 0.001);
    }

    @Test
    public void shouldParseXmlWithSax() {
        DiamondFund fund = new SaxGemParser().parse(resource("gems.xml"));

        assertEquals(6, fund.getGems().size());
        assertEquals("Діамант Надія", fund.getGems().get(0).getName());
        assertEquals("Індія", fund.getGems().get(0).getOrigin());
    }

    @Test
    public void shouldParseXmlWithDom() {
        DiamondFund fund = new DomGemParser().parse(resource("gems.xml"));

        assertEquals(6, fund.getGems().size());
        assertEquals("М'янма", fund.getGems().get(1).getOrigin());
        assertEquals(88, fund.getGems().get(1).getVisualParameters().getTransparency());
    }

    @Test
    public void shouldParseXmlWithStax() {
        DiamondFund fund = new StaxGemParser().parse(resource("gems.xml"));

        assertEquals(6, fund.getGems().size());
        assertEquals("Аметист Урал", fund.getGems().get(4).getName());
        assertEquals(6, fund.getGems().get(4).getVisualParameters().getFacets());
    }

    @Test
    public void shouldGetSameResultsFromAllParsers() {
        DiamondFund saxFund = new SaxGemParser().parse(resource("gems.xml"));
        DiamondFund domFund = new DomGemParser().parse(resource("gems.xml"));
        DiamondFund staxFund = new StaxGemParser().parse(resource("gems.xml"));

        assertEquals(saxFund.getGems().size(), domFund.getGems().size());
        assertEquals(saxFund.getGems().size(), staxFund.getGems().size());

        for (int i = 0; i < saxFund.getGems().size(); i++) {
            assertSameGem(saxFund.getGems().get(i), domFund.getGems().get(i));
            assertSameGem(saxFund.getGems().get(i), staxFund.getGems().get(i));
        }
    }

    @Test
    public void shouldSortGemsByValue() {
        DiamondFund fund = new SaxGemParser().parse(resource("gems.xml"));

        fund.sortByValue();

        assertEquals("Аметист Урал", fund.getGems().get(0).getName());
        assertEquals("Діамант Надія",
                fund.getGems().get(fund.getGems().size() - 1).getName());
    }

    @Test
    public void shouldSortGemsByTransparency() {
        DiamondFund fund = new DomGemParser().parse(resource("gems.xml"));

        fund.sortByTransparency();

        assertEquals("Цитрин Мінас-Жерайс", fund.getGems().get(0).getName());
        assertEquals("Діамант Надія",
                fund.getGems().get(fund.getGems().size() - 1).getName());
    }

    @Test
    public void shouldFindGemsByTransparencyRange() {
        DiamondFund fund = new StaxGemParser().parse(resource("gems.xml"));

        ArrayList<Gem> gems = fund.findByTransparencyRange(80, 95);

        assertEquals(3, gems.size());
        for (Gem gem : gems) {
            int transparency = gem.getVisualParameters().getTransparency();
            assertTrue(transparency >= 80 && transparency <= 95);
        }
    }

    @Test
    public void shouldValidateCorrectXml() {
        XmlValidator validator = new XmlValidator();

        assertTrue(validator.validate(resource("gems.xml"), resource("gems.xsd")));
    }

    @Test
    public void shouldRejectIncorrectXml() {
        String incorrectXml = "<Gem><Gem id=\"G100\"><Name>Тест</Name>"
                + "<Preciousness>precious</Preciousness><Origin>Україна</Origin>"
                + "<VisualParameters><Color>червоний</Color>"
                + "<Transparency>150</Transparency><Facets>8</Facets>"
                + "</VisualParameters><Value>1</Value></Gem></Gem>";
        InputStream xml = new ByteArrayInputStream(
                incorrectXml.getBytes(StandardCharsets.UTF_8));

        assertFalse(new XmlValidator().validate(xml, resource("gems.xsd")));
    }

    @Test
    public void shouldTransformXmlWithXsl() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        new XsltTransformer().transform(resource("gems.xml"), resource("gems.xsl"), output);

        assertTrue(output.size() > 0);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder()
                .parse(new ByteArrayInputStream(output.toByteArray()));

        Element precious = (Element) document.getElementsByTagName("PreciousGems").item(0);
        Element semiPrecious =
                (Element) document.getElementsByTagName("SemiPreciousGems").item(0);
        assertNotNull(precious);
        assertNotNull(semiPrecious);
        assertEquals(4, precious.getElementsByTagName("Gem").getLength());
        assertEquals(2, semiPrecious.getElementsByTagName("Gem").getLength());
    }

    private void assertSameGem(Gem expected, Gem actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getPreciousness(), actual.getPreciousness());
        assertEquals(expected.getOrigin(), actual.getOrigin());
        assertEquals(expected.getVisualParameters().getColor(),
                actual.getVisualParameters().getColor());
        assertEquals(expected.getVisualParameters().getTransparency(),
                actual.getVisualParameters().getTransparency());
        assertEquals(expected.getVisualParameters().getFacets(),
                actual.getVisualParameters().getFacets());
        assertEquals(expected.getValue(), actual.getValue(), 0.001);
    }

    private InputStream resource(String name) {
        InputStream input = getClass().getClassLoader().getResourceAsStream(name);
        assertNotNull(input);
        return input;
    }
}