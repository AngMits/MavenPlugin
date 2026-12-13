package org.robotframework.mavenplugin;

import static org.apache.maven.api.plugin.testing.MojoExtension.getTestFile;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.shared.verifier.Verifier;
import org.apache.maven.shared.verifier.VerificationException;
import org.apache.maven.plugin.testing.AbstractMojoTestCase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@MojoTest
public class AcceptanceTestAndVerifyMojoIT {

    private static final String PLUGIN = "org.robotframework:robotframework-maven-plugin";
    private static final File testDir = getTestFile("src/test/projects/acceptance-and-verify");
    private static Verifier verifier;
    private static List<String> cliOptions;

    @BeforeAll
    protected static void setUp() throws Exception {
        verifier = new Verifier(testDir.getAbsolutePath());
        cliOptions = new ArrayList<>();
    }

    @Test
    public void testAcceptanceTestMojos()
            throws Exception {
        executeFailingGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testLibdocMojo() throws IOException, VerificationException {
        executeGoals(PLUGIN + ":libdoc");
        assertFilePresent("target/robotframework/libdoc/JustForIT.html");
    }

    @Test
    public void testOverrideFromCommandPrompt() throws IOException, VerificationException {
        cliOptions.add("-Dtests=successful*");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testOverrideListsFromCommandPrompt() throws IOException, VerificationException {
        cliOptions.add("-Dtests=foo,successful*,bar");
        cliOptions.add("-Dsuites=foo,successful*,bar");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testPomWithTestsConfigured() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_tests_configured.xml");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testVerificationIgnoresNonCritical() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_noncritical_failures.xml");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testPomWithTestsConfiguredOverridden() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_tests_configured.xml");
        cliOptions.add("-Dtests=failing*");
        executeFailingGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testOverrideVariable() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_tests_configured.xml");
        cliOptions.add("-Dtests=FailingBasedOnVariable");
        cliOptions.add("-Dvariables=VariableThatShouldBeOverridden:permanent,ExtraVariableFromPrompt:overridden");
        executeGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testClasspath() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_classpaths.xml");
        executeGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-classpath-acceptance.xml");
    }

    @Test
    public void testWithoutClasspath() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_without_classpaths.xml");
        executeGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-classpath-acceptance.xml");
    }

    @Test
    public void testPomWithExternalRunner() throws IOException, VerificationException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_external_runner.xml");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
	public void testVerificationIsSkippedIfTestsAre() throws IOException, VerificationException {
		cliOptions.add("-DskipATs");
		executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
	}

    private void assertFilePresent(String file) throws VerificationException {
        verifier.verifyFilePresent(new File(testDir, file).getAbsolutePath());
    }

    private void executeGoals(String... goals) throws VerificationException, IOException {
        verifier.setCliOptions(cliOptions);
        verifier.deleteDirectory("target/robotframework-reports");
        verifier.deleteDirectory("target/robotframework");
        verifier.executeGoals(Arrays.asList(goals));
        verifier.displayStreamBuffers();
        verifier.resetStreams();
    }

    private void executeFailingGoals(String... goals) throws IOException {
        verifier.setCliOptions(cliOptions);
        verifier.deleteDirectory("target/robotframework-reports");
        verifier.deleteDirectory("target/robotframework");
        try {
            verifier.executeGoals(Arrays.asList(goals));
            fail("verify goal should fail the build");
        } catch (VerificationException e) {
            String message = e.getMessage();
            assertThat(message, containsString("There are acceptance test failures"));
            System.out.println(message);
        }
        verifier.displayStreamBuffers();
        verifier.resetStreams();
    }

}
