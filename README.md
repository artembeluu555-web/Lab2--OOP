# Diamond Fund

Java 17 and Maven project for Laboratory Work 2, variant 2. The program stores gemstone data in XML, validates it with XSD, reads it with SAX, DOM, and StAX, sorts and searches the collection, and transforms the source XML with XSLT.

## Build and run

    mvn clean test
    mvn package
    java -cp target/classes com.lab.diamond.Main

The transformed XML is written to target/gems-transformed.xml.

## Project structure

    src/
      main/
        java/com/lab/diamond/
          Main.java
          model/                 Gem, VisualParameters, DiamondFund
          parser/                SAX, DOM, and StAX readers
          validation/            XSD validation
          transformation/        XSLT transformation
        resources/
          gems.xml
          gems.xsd
          gems.xsl
      test/java/com/lab/diamond/
        DiamondFundTest.java
    pom.xml
    .gitignore

The project uses the JDK XML APIs and java.util.logging; JUnit 5 is used for tests.