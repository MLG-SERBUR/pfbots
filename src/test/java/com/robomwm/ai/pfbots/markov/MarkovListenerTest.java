package com.robomwm.ai.pfbots.markov;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
