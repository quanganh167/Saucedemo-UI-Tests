package saucedemo.reporting;

import org.testng.*;
import org.testng.xml.XmlSuite;
import saucedemo.data.TestCaseData;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class SuiteReport implements ITestListener, IReporter {
    @Override
    public void onTestSuccess(ITestResult result) {
        print("PASS", result);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        print("FAIL", result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        print("SKIP", result);
    }

    private void print(String status, ITestResult result) {
        System.out.printf(Locale.ROOT, "[%s] %s %s (%.2fs)%n",
                status, caseId(result), result.getName(), seconds(result));
    }

    @Override
    public void generateReport(List<XmlSuite> definitions, List<ISuite> suites, String outputDirectory) {
        List<ITestResult> results = new ArrayList<>();
        List<ITestResult> configurationErrors = new ArrayList<>();
        for (ISuite suite : suites) {
            for (ISuiteResult run : suite.getResults().values()) {
                ITestContext context = run.getTestContext();
                results.addAll(context.getPassedTests().getAllResults());
                results.addAll(context.getFailedTests().getAllResults());
                results.addAll(context.getSkippedTests().getAllResults());
                configurationErrors.addAll(context.getFailedConfigurations().getAllResults());
            }
        }
        results.sort(Comparator.comparing(SuiteReport::caseId).thenComparing(ITestResult::getName));

        StringBuilder html = new StringBuilder("""
                <!doctype html><html lang="vi"><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Kết quả kiểm thử SauceDemo</title>
                <style>
                body {font: 15px/1.55 system-ui,sans-serif; color:#17253a; background:#f4f6f9; margin:0}
                main {max-width:1100px; margin:2rem auto; padding:0 1rem}
                table {width:100%; border-collapse:collapse; background:white}
                th,td {padding:.65rem; border-bottom:1px solid #d9e1ea; text-align:left; vertical-align:top}
                .PASS {color:#116440} .FAIL {color:#a32225} .SKIP {color:#815308}
                summary {cursor:pointer} pre {white-space:pre-wrap; overflow-wrap:anywhere}
                </style><main><h1>Kết quả kiểm thử SauceDemo</h1>
                """);
        for (String status : List.of("PASS", "FAIL", "SKIP")) {
            long count = results.stream().filter(result -> status(result).equals(status)).count();
            html.append("<strong class=\"").append(status).append("\">").append(status).append(" ")
                    .append(count).append("</strong>&emsp;");
        }

        if (!configurationErrors.isEmpty()) {
            html.append("<h2>Lỗi cấu hình TestNG</h2><ul>");
            for (ITestResult error : configurationErrors) {
                html.append("<li>").append(escape(error.getName())).append(" <code>")
                        .append(escape(reason(error))).append("</code></li>");
            }
            html.append("</ul>");
        }

        html.append("<h2>Chi tiết từng lượt</h2><table><thead><tr><th>Mã case</th><th>Trạng thái</th>")
                .append("<th>Thời gian</th><th>Kịch bản và đối chiếu</th></tr></thead><tbody>");
        for (ITestResult result : results) {
            appendResult(html, result);
        }
        html.append("</tbody></table></main></html>");

        Path report = Path.of(outputDirectory, "saucedemo-summary.html");
        try {
            Files.createDirectories(report.getParent());
            Files.writeString(report, html, StandardCharsets.UTF_8);
            System.out.println("Báo cáo SauceDemo: " + report.toAbsolutePath());
        } catch (IOException error) {
            throw new UncheckedIOException("Không ghi được báo cáo " + report, error);
        }
    }

    private static void appendResult(StringBuilder html, ITestResult result) {
        String status = status(result);
        TestCaseData row = caseData(result);
        html.append("<tr><td>").append(escape(caseId(result))).append("</td><td class=\"").append(status)
                .append("\">").append(status).append("</td><td>")
                .append(String.format(Locale.ROOT, "%.2f s", seconds(result))).append("</td><td><details><summary>")
                .append(escape(result.getTestClass().getRealClass().getSimpleName() + "." + result.getName()))
                .append("</summary>");
        if (row != null) {
            html.append("<p>").append(escape(row.value("Description"))).append("</p><p>Mong đợi: ")
                    .append(escape(row.value("ExpectedResult"))).append("</p>");
        }
        html.append("<pre>").append(escape(String.join("\n", Reporter.getOutput(result)))).append("</pre>");
        if (result.getThrowable() != null) {
            html.append("<pre>").append(escape(reason(result))).append("</pre>");
        }
        html.append("</details></td></tr>");
    }

    private static TestCaseData caseData(ITestResult result) {
        for (Object parameter : result.getParameters()) {
            if (parameter instanceof TestCaseData row) {
                return row;
            }
        }
        return null;
    }

    private static String caseId(ITestResult result) {
        TestCaseData row = caseData(result);
        return row == null ? "—" : row.id();
    }

    private static String status(ITestResult result) {
        return switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.SKIP -> "SKIP";
            default -> "FAIL";
        };
    }

    private static double seconds(ITestResult result) {
        return Math.max(0, result.getEndMillis() - result.getStartMillis()) / 1000.0;
    }

    private static String reason(ITestResult result) {
        Throwable error = result.getThrowable();
        return error == null ? "" : error.toString().replace("secret_sauce", "[redacted]");
    }

    private static String escape(String input) {
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
