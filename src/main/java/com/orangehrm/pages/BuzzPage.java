package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class BuzzPage extends BasePage {

    // Locators verified against OrangeHRM OS 5.x DOM
    private final By buzzNewsfeedHeader = By.xpath("//h6[normalize-space()='Buzz'] | //p[normalize-space()='Buzz Newsfeed'] | //button[contains(.,'Buzz Newsfeed')]");
    private final By postTextarea = By.xpath("//textarea[contains(@class,'oxd-buzz-post-input')]");
    private final By postButton = By.xpath("//button[@type='submit' and normalize-space()='Post']");
    private final By allPostsBodyText = By.xpath("//p[contains(@class,'orangehrm-buzz-post-body-text')]");
    private final By postCards = By.cssSelector(".oxd-sheet.orangehrm-buzz");
    private final By postBodyInsideCard = By.cssSelector(".orangehrm-buzz-post-body-text");
    private final By postOptionsButtonInsideCard = By.xpath(".//button[.//i[contains(@class,'bi-three-dots')]]");
    private final By deletePostOption = By.xpath("//li[contains(@class,'orangehrm-buzz-post-header-config-item') and normalize-space()='Delete Post']");
    private final By editPostOption = By.xpath("//li[contains(@class,'orangehrm-buzz-post-header-config-item') and normalize-space()='Edit Post']");
    private final By editPostTextarea = By.xpath("//div[contains(@class,'oxd-dialog-sheet')]//textarea[contains(@class,'oxd-buzz-post-input')]");
    private final By editPostSubmitButton = By.xpath("//div[contains(@class,'oxd-dialog-sheet')]//button[@type='submit' and normalize-space()='Post']");
    private final By successToast = By.className("oxd-toast");

    public BuzzPage(WebDriver driver) {
        super(driver);
    }

    public boolean isBuzzNewsfeedVisible() {
        return isDisplayed(buzzNewsfeedHeader);
    }

    public void enterPostMessage(String message) {
        type(postTextarea, message);
    }

    public void clickPost() {
        click(postButton);
        waitForSpinnerToDisappear();
        waitForInvisibility(successToast);
    }

    public void createPost(String message) {
        enterPostMessage(message);
        clickPost();
    }

    public boolean isPostPresentInFeed(String expectedMessage) {
        waitForSpinnerToDisappear();
        try {
            return wait.until(d -> d.findElements(allPostsBodyText).stream()
                    .anyMatch(post -> post.getText().trim().contains(expectedMessage)));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Edit an existing Buzz feed post matching currentMessage and save updatedMessage.
     */
    public void editPost(String currentMessage, String updatedMessage) {
        openPostMenuOption(currentMessage, editPostOption);
        type(editPostTextarea, updatedMessage);
        click(editPostSubmitButton);
        waitForSpinnerToDisappear();
        waitForInvisibility(successToast);
    }

    /**
     * Delete the Buzz feed post whose body matches the expected message.
     */
    public void deletePost(String expectedMessage) {
        openPostMenuOption(expectedMessage, deletePostOption);
        confirmDelete();
        waitForInvisibility(successToast);
    }

    private void openPostMenuOption(String expectedMessage, By menuOptionLocator) {
        waitForSpinnerToDisappear();
        // Match post body in Java so apostrophes or quotes in Faker text never break XPath
        WebElement optionsButton = wait.until(d -> d.findElements(postCards).stream()
                .filter(card -> card.findElements(postBodyInsideCard).stream()
                        .anyMatch(body -> body.getText().trim().contains(expectedMessage)))
                .findFirst()
                .map(card -> card.findElement(postOptionsButtonInsideCard))
                .orElse(null));
        click(optionsButton);
        click(menuOptionLocator);
    }

    public boolean isPostRemovedFromFeed(String expectedMessage) {
        waitForSpinnerToDisappear();
        try {
            return wait.until(d -> d.findElements(allPostsBodyText).stream()
                    .noneMatch(post -> post.getText().trim().contains(expectedMessage)));
        } catch (Exception e) {
            return false;
        }
    }
}
