package org.robotframework.mavenplugin;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.plugin.Mojo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertTrue;


public class LibDocMojoTest
        extends AbstractRFMojoTestCase {

    private final static String outputDirectory = "target/robotframework/libdoc/";
    private final static String htmlResourceLibDoc = outputDirectory + "html_resource.html";
    private final static String javalibLibDoc = outputDirectory + "ExampleLib.html";
    private final static String mylibLibDoc = outputDirectory + "mylib.html";
    private final static String mypackageMylibLibDoc = outputDirectory + "mypackage.mylib.html";

    @BeforeAll
    protected static void setUp()
            throws Exception {
        File outputDir = new File(outputDirectory);
        outputDir.mkdirs();
        deleteDocument(htmlResourceLibDoc);
        deleteDocument(javalibLibDoc);
        deleteDocument(mylibLibDoc);
        deleteDocument(mypackageMylibLibDoc);
    }

    @Test
    @InjectMojo(
            goal = "libdoc",
            pom = "src/test/resources/pom-libdoc.xml"
    )
    public void testLibDocForJavaResource(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        assertTrue(new File(javalibLibDoc).exists(), javalibLibDoc + " not found");
    }

    @Test
    @InjectMojo(
            goal = "libdoc",
            pom = "src/test/resources/pom-libdoc-robotfile.xml"
    )
    public void testLibDocForTxtResource(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        assertTrue(new File(htmlResourceLibDoc).exists(), htmlResourceLibDoc + " not found");

    }

    @Test
    @InjectMojo(
            goal = "libdoc",
            pom = "src/test/resources/pom-libdoc-libraryname-python.xml"
    )
    public void testLibDocForLibraryNamePython(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        assertTrue(new File(mylibLibDoc).exists(), mylibLibDoc + " not found");

    }

    @Test
    @InjectMojo(
            goal = "libdoc",
            pom = "src/test/resources/pom-libdoc-libraryname-python-subpackage.xml"
    )
    public void testLibDocForLibraryNamePythonWithPackage(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        assertTrue(new File(mypackageMylibLibDoc).exists(), mypackageMylibLibDoc + " not found");

    }

    @Test
    @InjectMojo(
            goal = "libdoc",
            pom = "src/test/resources/pom-libdoc-libraryname-java.xml"
    )
    public void testLibDocForLibraryNameJava(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        assertTrue(new File(javalibLibDoc).exists(), javalibLibDoc + " not found");

    }
}
