package commons;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;

/**
 * Screenshots for the Allure report. The bubble a browser shows for an invalid field ("Please include an '@'...") is browser
 * UI, not part of the page, so a screenshot never has it: when the focused field has such a message, a box that looks like the
 * bubble is drawn under the field just for the screenshot, then removed.
 */
public final class Screenshots {
    private static final Logger log = LogManager.getLogger(Screenshots.class);

    private static final String DRAW_BUBBLE_JS = """
            var el = document.activeElement;
            if (!el || el === document.body || !el.validationMessage) { return ''; }
            var old = document.getElementById('qa-validation-bubble');
            if (old) { old.remove(); }
            var rect = el.getBoundingClientRect();
            var bubble = document.createElement('div');
            bubble.id = 'qa-validation-bubble';
            bubble.style.cssText = 'position:fixed;z-index:2147483647;left:' + Math.max(8, rect.left) + 'px;top:' + (rect.bottom + 8)
                + 'px;max-width:440px;background:#fff;color:#222;border:1px solid #c8c8c8;border-radius:6px;'
                + 'box-shadow:0 2px 8px rgba(0,0,0,.35);padding:8px 14px 8px 42px;font:14px Arial,sans-serif;line-height:1.35;';
            var icon = document.createElement('div');
            icon.textContent = '!';
            icon.style.cssText = 'position:absolute;left:9px;top:8px;width:22px;height:22px;background:#f06e00;color:#fff;'
                + 'font:bold 15px Arial,sans-serif;text-align:center;line-height:22px;border-radius:3px;';
            bubble.appendChild(icon);
            bubble.appendChild(document.createTextNode(el.validationMessage));
            document.body.appendChild(bubble);
            return el.validationMessage;
            """;
    private static final String REMOVE_BUBBLE_JS = "var b = document.getElementById('qa-validation-bubble'); if (b) { b.remove(); }";

    private Screenshots() {
    }

    /** Attaches a screenshot of the page as it is now; false when none could be taken (no driver, an alert is open...). */
    public static boolean attach(WebDriver driver, String name) {
        if (driver == null) {
            return false;
        }
        boolean bubble = false;
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            try {
                bubble = !String.valueOf(js.executeScript(DRAW_BUBBLE_JS)).isEmpty();
            } catch (RuntimeException e) {
                log.debug("No validation bubble drawn: {}", e.getMessage());
            }
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(bubble ? name + " (bubble of the browser drawn again)" : name, "image/png",
                    new ByteArrayInputStream(png), "png");
            return true;
        } catch (RuntimeException e) {
            log.warn("Screenshot '{}' not taken: {}", name, e.getMessage());
            return false;
        } finally {
            if (bubble) {
                try {
                    ((JavascriptExecutor) driver).executeScript(REMOVE_BUBBLE_JS);
                } catch (RuntimeException e) {
                    log.debug("Bubble not removed: {}", e.getMessage());
                }
            }
        }
    }
}
