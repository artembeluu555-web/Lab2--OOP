<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="xml" indent="yes" encoding="UTF-8"/>

    <xsl:template match="/Gem">
        <DiamondFund>
            <PreciousGems>
                <xsl:for-each select="Gem[Preciousness='precious']">
                    <xsl:apply-templates select="."/>
                </xsl:for-each>
            </PreciousGems>
            <SemiPreciousGems>
                <xsl:for-each select="Gem[Preciousness='semi-precious']">
                    <xsl:apply-templates select="."/>
                </xsl:for-each>
            </SemiPreciousGems>
        </DiamondFund>
    </xsl:template>

    <xsl:template match="Gem">
        <Gem>
            <xsl:copy-of select="@id"/>
            <xsl:copy-of select="Name|Preciousness|Origin|VisualParameters|Value"/>
        </Gem>
    </xsl:template>
</xsl:stylesheet>