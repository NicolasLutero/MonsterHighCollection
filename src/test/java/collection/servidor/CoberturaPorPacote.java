package collection.servidor;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

public final class CoberturaPorPacote {

    private static final String GREEN = "\u001B[92m";
    private static final String YELLOW = "\u001B[93m";
    private static final String RED = "\u001B[91m";
    private static final String RESET = "\u001B[0m";

    private CoberturaPorPacote() {
    }

    public static void main(String[] args) throws Exception {
        Path report = Path.of("target", "site", "jacoco", "jacoco.xml");
        if (!Files.isRegularFile(report)) {
            throw new IllegalStateException(
                    "Relatório JaCoCo não encontrado: " + report
                            + ". Gere-o primeiro com .\\mvnw.cmd clean verify");
        }

        printReport(report);
    }

    static void printReport(Path report) throws Exception {
        Map<String, Coverage> packages = lerPacotes(report);
        if (packages.isEmpty()) {
            throw new IllegalStateException("O relatório JaCoCo não contém pacotes com cobertura.");
        }
        imprimir(packages);
    }

    private static Map<String, Coverage> lerPacotes(Path report)
            throws Exception {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty("javax.xml.stream.isSupportingExternalEntities", false);

        Map<String, Coverage> packages = new TreeMap<>();
        try (InputStream input = Files.newInputStream(report)) {
            XMLStreamReader reader = factory.createXMLStreamReader(input);
            String currentPackage = null;
            Coverage packageCoverage = null;
            while (reader.hasNext()) {
                int event = reader.next();
                if (event == XMLStreamConstants.START_ELEMENT) {
                    if ("package".equals(reader.getLocalName())) {
                        currentPackage = reader.getAttributeValue(null, "name")
                                .replace('/', '.');
                        packageCoverage = new Coverage();
                    } else if ("counter".equals(reader.getLocalName())
                            && currentPackage != null
                            && "LINE".equals(reader.getAttributeValue(null, "type"))) {
                        packageCoverage = new Coverage(
                                parseCount(reader, "covered"),
                                parseCount(reader, "missed"));
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT
                        && "package".equals(reader.getLocalName())
                        && currentPackage != null) {
                    packages.put(currentPackage, packageCoverage);
                    currentPackage = null;
                    packageCoverage = null;
                }
            }
            reader.close();
        } catch (XMLStreamException e) {
            throw new IllegalStateException("Não foi possível ler o relatório JaCoCo.", e);
        }
        return packages;
    }

    private static int parseCount(XMLStreamReader reader, String attribute) {
        return Integer.parseInt(reader.getAttributeValue(null, attribute));
    }

    private static void imprimir(Map<String, Coverage> packages) {
        long coveredTotal = 0;
        long missedTotal = 0;

        System.out.println();
        System.out.println("=".repeat(72));
        System.out.println(" COBERTURA DE CODIGO POR PACOTE (linhas)");
        System.out.println("=".repeat(72));
        System.out.printf("%-52s %12s %12s%n", "Pacote", "Linhas", "Cobertura");
        System.out.println("-".repeat(72));

        for (Map.Entry<String, Coverage> entry : packages.entrySet()) {
            Coverage coverage = entry.getValue();
            coveredTotal += coverage.covered;
            missedTotal += coverage.missed;
            String lines = coverage.total() == 0
                    ? "-"
                    : "%d/%d".formatted(coverage.covered, coverage.total());
            String percentage = coverage.total() == 0
                    ? "N/A"
                    : formatPercentage(coverage.percentage());
            System.out.printf("%-52s %12s %12s%n",
                    entry.getKey(),
                    lines,
                    coverage.total() == 0 ? percentage : color(percentage, coverage.percentage()));
        }

        Coverage total = new Coverage(coveredTotal, missedTotal);
        System.out.println("-".repeat(72));
        System.out.printf("%-52s %12s %12s%n",
                "TOTAL",
                "%d/%d".formatted(total.covered, total.total()),
                color(formatPercentage(total.percentage()), total.percentage()));
        System.out.println("=".repeat(72));
    }

    private static String formatPercentage(double percentage) {
        return "%.2f%%".formatted(percentage);
    }

    private static String color(String text, double percentage) {
        String color = percentage >= 80 ? GREEN : percentage >= 50 ? YELLOW : RED;
        return System.console() == null ? text : color + text + RESET;
    }

    private static final class Coverage {
        private final long covered;
        private final long missed;

        private Coverage() {
            this(0, 0);
        }

        private Coverage(long covered, long missed) {
            this.covered = covered;
            this.missed = missed;
        }

        private double percentage() {
            long total = total();
            return total == 0 ? 100 : covered * 100.0 / total;
        }

        private long total() {
            return covered + missed;
        }
    }
}
