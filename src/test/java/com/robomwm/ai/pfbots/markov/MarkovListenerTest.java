package com.robomwm.ai.pfbots.markov;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkovListenerTest {
    @Test
    void promptMessagesSeparateHistoryReplyTargetAndTrigger() {
        List<String> history = List.of("<Hero> earlier message", "<MasterOEBot> earlier reply");

        List<String> promptMessages = MarkovListener.buildReplyPromptMessages(
                history, "<Hero> referenced message", "<Hero> @paraokabot answer this");

        assertEquals(List.of(
                "Recent channel history (oldest first):",
                "<Hero> earlier message",
                "<MasterOEBot> earlier reply",
                "Replying to: <Hero> referenced message",
                "Triggering message: <Hero> @paraokabot answer this"
        ), promptMessages);
        assertEquals(List.of("<Hero> earlier message", "<MasterOEBot> earlier reply"), history);
    }

    @Test
    void promptMessagesOmitAbsentReplyTarget() {
        assertEquals(List.of(
                "Recent channel history (oldest first):",
                "<Hero> earlier message",
                "Triggering message: <Hero> hello"
        ), MarkovListener.buildReplyPromptMessages(
                List.of("<Hero> earlier message"), null, "<Hero> hello"));
    }

    @Test
    void imagePlaceholderCarriesIdForLog() {
        MarkovListener.PendingImage image = new MarkovListener.PendingImage("12345", "pic.png", "image/png", 100, "https://example.invalid/pic.png");
        assertEquals("[image id=12345 file=pic.png]", MarkovListener.imagePlaceholder(image));
    }

    @Test
    void paseoIsPreferredForImageCuesButNotBotMessages() {
        assertTrue(MarkovListener.shouldUsePaseo(false, true, false, "look", List.of()));
        assertTrue(MarkovListener.shouldUsePaseo(false, false, true, "look", List.of()));
        assertTrue(MarkovListener.shouldUsePaseo(false, false, false, "what is in this picture?", List.of()));
        assertTrue(MarkovListener.shouldUsePaseo(false, false, false, "why did you react to that message?", List.of()));
        assertTrue(MarkovListener.shouldUsePaseo(false, false, false, "what was your reaction to my joke?", List.of()));
        assertTrue(MarkovListener.shouldUsePaseo(false, false, false, "hello", List.of("<user> [image id=123 file=pic.png]")));
        assertFalse(MarkovListener.shouldUsePaseo(false, false, false, "hello", List.of()));
        assertFalse(MarkovListener.shouldUsePaseo(true, true, true, "what is in this image?", List.of()));
    }

    @Test
    void formatMessageContentWithImages() {
        MarkovListener.PendingImage image = new MarkovListener.PendingImage("123", "comic.png", "image/png", 100, "url");
        // Image only
        assertEquals("[image id=123 file=comic.png]", MarkovListener.formatMessageContentWithImages("", List.of(image)));
        assertEquals("[image id=123 file=comic.png]", MarkovListener.formatMessageContentWithImages(null, List.of(image)));

        // Text + image
        assertEquals("Thoughts? [image id=123 file=comic.png]", MarkovListener.formatMessageContentWithImages("Thoughts?", List.of(image)));

        // No duplication if placeholder already present
        assertEquals("Thoughts? [image id=123 file=comic.png]", MarkovListener.formatMessageContentWithImages("Thoughts? [image id=123 file=comic.png]", List.of(image)));

        // Empty images list
        assertEquals("hello", MarkovListener.formatMessageContentWithImages("hello", List.of()));
    }

    @Test
    void injectReplyContextWithImagePlaceholder() {
        String line = "<🐧> @MasterOEbot can you read this image, what does it say?";
        String context = "(replying to MasterOE: \"Thoughts? [image id=123 file=reading_order.png]\") ";
        String injected = MarkovListener.injectReplyContext(line, context);
        assertEquals("<🐧> (replying to MasterOE: \"Thoughts? [image id=123 file=reading_order.png]\") @MasterOEbot can you read this image, what does it say?", injected);
    }

    @Test
    void imageCachePathUsesIdAndFileExtension() {
        MarkovListener.PendingImage image = new MarkovListener.PendingImage("12345", "photo.JPG", "image/jpeg", 100, "https://example.invalid/photo.JPG");
        assertEquals("data/markov/999/images/12345.jpg", MarkovListener.imageCachePath(999, image).toString().replace('\\', '/'));
        MarkovListener.PendingImage noExt = new MarkovListener.PendingImage("7", "blob", "image/webp", 100, "https://example.invalid/blob");
        assertEquals("data/markov/999/images/7.webp", MarkovListener.imageCachePath(999, noExt).toString().replace('\\', '/'));
    }
}
