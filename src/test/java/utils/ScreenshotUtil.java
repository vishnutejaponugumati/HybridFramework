package utils;

import org.openqa.selenium.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Robust Screenshot utility for tests.
 *
 * - Ensures top-level frame, waits for ready state, hides common overlays,
 *   sets viewport size (useful for headless), and captures screenshot bytes.
 * - Tries full-page via TakesScreenshot, falls back to element screenshot (body)
 * - Writes PNG to target/screenshots and returns both path and bytes.
 */
public final class ScreenshotUtil {
    private ScreenshotUtil() {}

    public static class Result {
        public final Path path;
        public final byte[] bytes;
        public Result(Path path, byte[] bytes) { this.path = path; this.bytes = bytes; }
    }

    /**
     * Capture a screenshot safely and return Result (path + bytes) or null on failure.
     * Call this while the WebDriver is still alive (before quit).
     */
    public static Result takeScreenshot(WebDriver driver, String name) {
        if (driver == null) {
            System.err.println("ScreenshotUtil.takeScreenshot: driver is null");
            return null;
        }

        try {
            // switch to top-level context
            try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}

            // short wait for ready state
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(6))
                    .until(wd -> ((JavascriptExecutor) wd).executeScript("return document.readyState").equals("complete"));
            } catch (Exception ignored) {}

            // hide common overlays that may cover the page
            try {
                String hideScript =
                    "['.cookie-consent','.cookie-banner','.cc-window','.modal-backdrop','.newsletter-modal','.popup','.subscribe-modal']" +
                    ".forEach(s=>document.querySelectorAll(s).forEach(e=>{e.style.display='none'; e.style.visibility='hidden';}));";
                ((JavascriptExecutor) driver).executeScript(hideScript);
            } catch (Exception ignored) {}

            // ensure viewport (useful for headless)
            Dimension originalSize = null;
            try {
                originalSize = driver.manage().window().getSize();
            } catch (Exception ignored) { /* some drivers (mobile) don't support window size */ }

            try {
                // Try to resize the window to the full page size so screenshot captures the full content.
                try {
                    Number w = (Number) ((JavascriptExecutor) driver).executeScript(
                        "return Math.max(document.body.scrollWidth, document.documentElement.scrollWidth," +
                        " document.body.offsetWidth, document.documentElement.offsetWidth, document.body.clientWidth, document.documentElement.clientWidth);");
                    Number h = (Number) ((JavascriptExecutor) driver).executeScript(
                        "return Math.max(document.body.scrollHeight, document.documentElement.scrollHeight," +
                        " document.body.offsetHeight, document.documentElement.offsetHeight, document.body.clientHeight, document.documentElement.clientHeight);");
                    int width = Math.max(w.intValue(), 800);
                    int height = Math.max(h.intValue(), 600);
                    // cap sizes to avoid crashes for extremely large pages
                    int maxDim = 16384;
                    if (width > maxDim) width = maxDim;
                    if (height > maxDim) height = maxDim;
                    try {
                        if (originalSize == null || originalSize.getWidth() != width || originalSize.getHeight() != height) {
                            driver.manage().window().setSize(new Dimension(width, height));
                        }
                    } catch (Exception ignored) { /* some drivers won't allow resizing but it's fine */ }
                } catch (Exception ignored) {
                    // fallback to a sensible default viewport
                    try { driver.manage().window().setSize(new Dimension(1920, 1080)); } catch (Exception ignored2) {}
                }
            } catch (Exception ignored) {}

            // small pause to let UI settle
            try { Thread.sleep(500); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }

            // Attempt full-page screenshot via TakesScreenshot (and retry/fallback if we get a tiny/blank image)
            byte[] bytes = null;
            final int minGoodSize = 1000; // heuristic to consider a captured PNG as non-blank
            try {
                if (driver instanceof TakesScreenshot) {
                    bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                }
            } catch (WebDriverException wde) {
                System.err.println("ScreenshotUtil: TakesScreenshot failed: " + wde.getMessage());
            }

            // Fallback: element (html/body) screenshot if full-page returned empty or too small
            if (bytes == null || bytes.length < minGoodSize) {
                try {
                    WebElement html = driver.findElement(By.tagName("html"));
                    bytes = html.getScreenshotAs(OutputType.BYTES);
                    if (bytes == null || bytes.length < minGoodSize) {
                        WebElement body = driver.findElement(By.tagName("body"));
                        bytes = body.getScreenshotAs(OutputType.BYTES);
                    }
                } catch (Exception e) {
                    System.err.println("ScreenshotUtil: element fallback failed: " + e.getMessage());
                }
            }

            // If still blank or tiny, try switching to top-level context and retry
            if (bytes == null || bytes.length < minGoodSize) {
                try {
                    driver.switchTo().defaultContent();
                } catch (Exception ignored) {}
                try {
                    if (driver instanceof TakesScreenshot) {
                        bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                    }
                } catch (Exception ignored) {}
                if (bytes == null || bytes.length < minGoodSize) {
                    try {
                        WebElement html = driver.findElement(By.tagName("html"));
                        bytes = html.getScreenshotAs(OutputType.BYTES);
                    } catch (Exception ignored) {}
                }
            }

            // restore original size if we changed it
            try {
                if (originalSize != null) {
                    driver.manage().window().setSize(originalSize);
                }
            } catch (Exception ignored) {}

            if (bytes == null || bytes.length == 0) {
                System.err.println("ScreenshotUtil: no screenshot bytes captured");
                return null;
            }

            // write to file
            Path out = writeBytes(bytes, name);
            System.out.println("Screenshot saved: " + out.toAbsolutePath() + " size=" + bytes.length);
            return new Result(out, bytes);

        } catch (Exception e) {
            System.err.println("ScreenshotUtil.takeScreenshot unexpected error: " + e.getMessage());
            return null;
        }
    }
    private static Path writeBytes(byte[] bytes, String name) throws IOException {
        String safe = (name == null || name.trim().isEmpty()) ? "screenshot" : name.replaceAll("[^a-zA-Z0-9-_\\.]", "_");
        String ts = DateTimeFormatter.ISO_INSTANT.format(Instant.now()).replaceAll("[:]", "-");
        Path dir = Paths.get("target", "screenshots");
        if (!Files.exists(dir)) Files.createDirectories(dir);
        Path out = dir.resolve(safe + "-" + ts + ".png");
        Files.write(out, bytes);
        return out;
    }
}