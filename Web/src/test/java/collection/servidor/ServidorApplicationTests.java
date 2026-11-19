package collection.servidor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@SpringBootTest(properties = "estimador.servico.embutido.enabled=false")
public class ServidorApplicationTests {

    private static final String GREEN = "\u001B[92m";
    private static final String RED = "\u001B[91m";
    private static final String YELLOW = "\u001B[93m";
    private static final String BOLD = "\u001B[1m";
    private static final String RESET = "\u001B[0m";

    @Test
    void contextLoads() {
    }

    public static void main(String[] args) throws Exception {
        Path reports = Path.of("target", "surefire-reports");
        List<TestRecord> tests = readTests(reports);
        if (tests.isEmpty()) {
            throw new IllegalStateException(
                    "Nenhum teste encontrado em " + reports
                            + ". Execute primeiro .\\mvnw.cmd clean verify.");
        }

        printReport(tests);
        Path coverageReport = Path.of("target", "site", "jacoco", "jacoco.xml");
        if (Files.isRegularFile(coverageReport)) {
            CoberturaPorPacote.printReport(coverageReport);
        }

        if (tests.stream().anyMatch(test -> test.status == Status.FAILED
                || test.status == Status.ERROR)) {
            throw new IllegalStateException("A execução encontrou testes com falha.");
        }
    }

    private static List<TestRecord> readTests(Path reportDirectory) throws Exception {
        if (!Files.isDirectory(reportDirectory)) {
            throw new IllegalStateException("Relatórios de teste não encontrados: " + reportDirectory);
        }

        List<TestRecord> tests = new ArrayList<>();
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setExpandEntityReferences(false);

        try (var files = Files.list(reportDirectory)) {
            for (Path report : files.filter(path -> path.getFileName().toString().startsWith("TEST-")
                    && path.getFileName().toString().endsWith(".xml")).sorted().toList()) {
                var document = factory.newDocumentBuilder().parse(report.toFile());
                var cases = document.getElementsByTagName("testcase");
                for (int index = 0; index < cases.getLength(); index++) {
                    Element testcase = (Element) cases.item(index);
                    String className = testcase.getAttribute("classname");
                    int lastDot = className.lastIndexOf('.');
                    String packageName = lastDot < 0 ? "Raiz" : className.substring(0, lastDot);
                    String simpleClassName = lastDot < 0 ? className : className.substring(lastDot + 1);
                    TestRecord record = new TestRecord(
                            packageName,
                            simpleClassName,
                            testcase.getAttribute("name"),
                            parseDuration(testcase.getAttribute("time")));

                    for (Node node = testcase.getFirstChild(); node != null; node = node.getNextSibling()) {
                        if (!(node instanceof Element resultElement)) {
                            continue;
                        }
                        switch (resultElement.getTagName()) {
                            case "failure" -> {
                                record.status = Status.FAILED;
                                record.details = resultDetails(resultElement);
                            }
                            case "error" -> {
                                record.status = Status.ERROR;
                                record.details = resultDetails(resultElement);
                            }
                            case "skipped" -> {
                                record.status = Status.SKIPPED;
                                record.details = resultDetails(resultElement);
                            }
                            default -> {
                            }
                        }
                    }
                    tests.add(record);
                }
            }
        }
        return tests;
    }

    private static long parseDuration(String seconds) {
        try {
            return Math.round(Double.parseDouble(seconds) * 1000);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String resultDetails(Element element) {
        String details = element.getTextContent().trim();
        if (!details.isEmpty()) {
            return details;
        }
        return element.getAttribute("message");
    }

    private static void printReport(List<TestRecord> tests) {
        boolean colors = System.console() != null;
        Map<String, Map<String, List<TestRecord>>> packages = new TreeMap<>();
        for (TestRecord test : tests) {
            packages.computeIfAbsent(test.packageName, ignored -> new TreeMap<>())
                    .computeIfAbsent(test.className, ignored -> new ArrayList<>())
                    .add(test);
        }

        System.out.println();
        System.out.println("=".repeat(65));
        System.out.println(color(" RELATORIO DE TESTES ", BOLD, colors));
        System.out.println("=".repeat(65));

        packages.forEach((packageName, classes) -> {
            List<TestRecord> packageTests = classes.values().stream().flatMap(List::stream).toList();
            long passed = packageTests.stream().filter(test -> test.status == Status.PASSED).count();
            System.out.println();
            System.out.println(color(
                    "Pacote " + packageName + " (" + passed + "/" + packageTests.size() + ")",
                    groupColor(passed, packageTests.size()),
                    colors));

            classes.forEach((className, classTests) -> {
                long classPassed = classTests.stream()
                        .filter(test -> test.status == Status.PASSED)
                        .count();
                System.out.println("    " + color(
                        className + " (" + classPassed + "/" + classTests.size() + ")",
                        groupColor(classPassed, classTests.size()),
                        colors));
                classTests.stream()
                        .filter(test -> test.status != Status.PASSED)
                        .forEach(test -> System.out.println("        " + color(
                                test.name + "() -> " + test.status.label,
                                test.status == Status.SKIPPED ? YELLOW : RED,
                                colors)));
            });
        });

        long passed = tests.stream().filter(test -> test.status == Status.PASSED).count();
        long skipped = tests.stream().filter(test -> test.status == Status.SKIPPED).count();
        long failed = tests.stream().filter(test -> test.status == Status.FAILED
                || test.status == Status.ERROR).count();
        long duration = tests.stream().mapToLong(test -> test.durationMillis).sum();

        System.out.println();
        System.out.println("=".repeat(65));
        System.out.println(color(" RESUMO FINAL ", BOLD, colors));
        System.out.println("Testes executados: " + (tests.size() - skipped));
        System.out.println(color("Passaram: " + passed, GREEN, colors));
        System.out.println(color("Falharam: " + failed, RED, colors));
        System.out.println(color("Ignorados: " + skipped, YELLOW, colors));
        System.out.println("Duracao: " + duration + " ms");
        System.out.println("=".repeat(65));

        tests.stream()
                .filter(test -> !test.details.isBlank())
                .forEach(test -> {
                    System.out.println();
                    System.out.println(color(
                            test.packageName + " > " + test.className + " > " + test.name,
                            RED,
                            colors));
                    System.out.println(test.details);
                });
    }

    private static String groupColor(long passed, long total) {
        if (passed == total) {
            return GREEN;
        }
        return passed > 0 ? YELLOW : RED;
    }

    private static String color(String text, String color, boolean enabled) {
        return enabled ? color + text + RESET : text;
    }

    private enum Status {
        PASSED("Passou"),
        FAILED("Falhou"),
        ERROR("Erro"),
        SKIPPED("Ignorado");

        private final String label;

        Status(String label) {
            this.label = label;
        }
    }

    private static final class TestRecord {
        private final String packageName;
        private final String className;
        private final String name;
        private final long durationMillis;
        private Status status = Status.PASSED;
        private String details = "";

        private TestRecord(String packageName, String className, String name, long durationMillis) {
            this.packageName = packageName;
            this.className = className;
            this.name = name;
            this.durationMillis = durationMillis;
        }
    }
}
