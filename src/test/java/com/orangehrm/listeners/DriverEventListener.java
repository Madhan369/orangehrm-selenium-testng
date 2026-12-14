package com.orangehrm.listeners;

import com.orangehrm.utils.ExtentManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DriverEventListener implements WebDriverListener {

    private static final Logger logger = LogManager.getLogger(DriverEventListener.class);
    private static final Map<Character, String> KEY_LABELS = buildKeyLabels();
    private static final Map<String, String> ICON_LABELS = Map.ofEntries(
            Map.entry("bi-trash", "Delete"),
            Map.entry("bi-trash-fill", "Delete"),
            Map.entry("bi-pencil", "Edit"),
            Map.entry("bi-pencil-fill", "Edit"),
            Map.entry("bi-plus", "Add"),
            Map.entry("bi-plus-lg", "Add"),
            Map.entry("bi-eye", "View"),
            Map.entry("bi-eye-fill", "View"),
            Map.entry("bi-download", "Download"),
            Map.entry("bi-check", "Confirm"),
            Map.entry("bi-check-lg", "Confirm"),
            Map.entry("bi-x", "Close"),
            Map.entry("bi-x-lg", "Close"),
            Map.entry("bi-search", "Search"),
            Map.entry("bi-three-dots", "Post Options"),
            Map.entry("bi-three-dots-vertical", "More Options")
    );

    private static Map<Character, String> buildKeyLabels() {
        Map<Character, String> map = new HashMap<>();
        for (Keys key : Keys.values()) {
            if (key != Keys.NULL && key.length() > 0) {
                map.putIfAbsent(key.charAt(0), "[" + key.name() + "]");
            }
        }
        return Map.copyOf(map);
    }

    @Override
    public void beforeGet(WebDriver driver, String url) {
        logger.info("[EVENT] Navigating to URL: {}", url);
        ExtentManager.logInfo("Navigated to: " + escapeHtml(url));
    }

    @Override
    public void beforeClick(WebElement element) {
        String desc = getElementDescription(element);
        logger.info("[EVENT] Clicking {}", desc);
        ExtentManager.logInfo("Clicked " + escapeHtml(desc));
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        String desc = getElementDescription(element);
        if (isClearKeySequence(keysToSend)) {
            logger.debug("[EVENT] Clearing text in {}", desc);
            return;
        }
        String text = formatKeys(element, keysToSend);
        logger.info("[EVENT] Typed '{}' into {}", text, desc);
        ExtentManager.logInfo("Typed <b>'" + escapeHtml(text) + "'</b> into " + escapeHtml(desc));
    }

    @Override
    public void beforeFindElement(WebDriver driver, By locator) {
        logger.debug("[EVENT] Finding element by locator: {}", locator);
    }

    private String getElementDescription(WebElement element) {
        try {
            String tag = safeTrim(element.getTagName()).toLowerCase();
            String type = safeTrim(element.getAttribute("type")).toLowerCase();
            boolean isInputControl = "input".equals(tag) || "textarea".equals(tag) || "select".equals(tag);
            boolean isButtonControl = "button".equals(tag) || ("input".equals(tag) && ("submit".equals(type) || "button".equals(type)));

            String label = isInputControl && !isButtonControl
                    ? resolveInputLabel(element)
                    : resolveActionLabel(element);

            if (isButtonControl) {
                return label.isEmpty() ? "button" : "'" + label + "' button";
            }
            if ("a".equals(tag)) {
                return label.isEmpty() ? "link" : "'" + label + "' link";
            }
            if (isInputControl) {
                return label.isEmpty() ? "input field" : label + " field";
            }
            return label.isEmpty() ? "element" : "'" + label + "'";
        } catch (Exception e) {
            return "element";
        }
    }

    private String resolveInputLabel(WebElement element) {
        String ariaLabel = safeTrim(element.getAttribute("aria-label"));
        if (!ariaLabel.isEmpty()) {
            return ariaLabel;
        }

        String placeholder = safeTrim(element.getAttribute("placeholder"));
        if (!placeholder.isEmpty() && !"Type for hints...".equalsIgnoreCase(placeholder)) {
            return placeholder;
        }

        String groupLabel = findGroupLabel(element);
        if (!groupLabel.isEmpty()) {
            return groupLabel;
        }

        String name = safeTrim(element.getAttribute("name"));
        if (!name.isEmpty()) {
            return formatIdentifier(name);
        }

        return placeholder;
    }

    private String resolveActionLabel(WebElement element) {
        String text = safeTrim(element.getText()).replaceAll("\\s+", " ");
        if (!text.isEmpty() && text.length() <= 40) {
            return text;
        }
        String ariaLabel = safeTrim(element.getAttribute("aria-label"));
        if (!ariaLabel.isEmpty()) {
            return ariaLabel;
        }
        String title = safeTrim(element.getAttribute("title"));
        if (!title.isEmpty()) {
            return title;
        }
        String value = safeTrim(element.getAttribute("value"));
        if (!value.isEmpty() && value.length() <= 40) {
            return value;
        }
        return resolveIconLabel(element);
    }

    private String resolveIconLabel(WebElement element) {
        try {
            List<WebElement> icons = element.findElements(By.xpath(".//i[contains(@class,'bi-')]"));
            if (!icons.isEmpty()) {
                String classes = safeTrim(icons.get(0).getAttribute("class"));
                for (String token : classes.split("\\s+")) {
                    if (ICON_LABELS.containsKey(token)) {
                        return ICON_LABELS.get(token);
                    }
                    if (token.startsWith("bi-") && token.length() > 3) {
                        String clean = token.substring(3).replace("-fill", "").replace("-lg", "");
                        return formatIdentifier(clean);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private String findGroupLabel(WebElement element) {
        try {
            List<WebElement> labels = element.findElements(
                    By.xpath("./ancestor::div[contains(@class,'oxd-input-group')][1]//label"));
            if (!labels.isEmpty()) {
                return safeTrim(labels.get(0).getText());
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private String formatIdentifier(String raw) {
        String spaced = raw.replaceAll("([a-z])([A-Z])", "$1 $2").replace('_', ' ').replace('-', ' ').trim();
        if (spaced.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isClearKeySequence(CharSequence... keysToSend) {
        if (keysToSend == null || keysToSend.length != 2 || keysToSend[0] == null || keysToSend[1] == null) {
            return false;
        }
        String first = keysToSend[0].toString();
        String second = keysToSend[1].toString();
        boolean isSelectAll = (first.contains(Keys.CONTROL.toString()) || first.contains(Keys.COMMAND.toString()))
                && first.toLowerCase().contains("a");
        return isSelectAll && second.equals(Keys.BACK_SPACE.toString());
    }

    private String formatKeys(WebElement element, CharSequence... keysToSend) {
        try {
            if ("password".equalsIgnoreCase(element.getAttribute("type"))) {
                return "********";
            }
        } catch (Exception ignored) {
        }
        if (keysToSend == null || keysToSend.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        char nullKey = Keys.NULL.charAt(0);
        for (CharSequence cs : keysToSend) {
            if (cs == null) {
                continue;
            }
            String str = cs.toString();
            for (int i = 0; i < str.length(); i++) {
                char ch = str.charAt(i);
                if (ch == nullKey) {
                    continue;
                }
                sb.append(KEY_LABELS.getOrDefault(ch, String.valueOf(ch)));
            }
        }
        return sb.toString();
    }

    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
