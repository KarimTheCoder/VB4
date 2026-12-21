package com.fortitude.shamsulkarim.ieltsfordory.ui.train;

import org.junit.Assert;
import org.junit.Test;

public class TrainFinishedActivityTest {

    @Test
    public void resolveInitialLearnedStateDefaultsToTrueUnlessStoredFalse() {
        Assert.assertEquals("true", TrainFinishedActivity.resolveInitialLearnedState("true"));
        Assert.assertEquals("true", TrainFinishedActivity.resolveInitialLearnedState("True"));
        Assert.assertEquals("true", TrainFinishedActivity.resolveInitialLearnedState(""));
        Assert.assertEquals("true", TrainFinishedActivity.resolveInitialLearnedState(null));
        Assert.assertEquals("false", TrainFinishedActivity.resolveInitialLearnedState("false"));
        Assert.assertEquals("false", TrainFinishedActivity.resolveInitialLearnedState("FALSE"));
        Assert.assertEquals("false", TrainFinishedActivity.resolveInitialLearnedState("  false  "));
    }

    @Test
    public void toggleLearnedStateFlipsBetweenTrueAndFalse() {
        String afterFirstTap = TrainFinishedActivity.toggleLearnedState("true");
        Assert.assertEquals("false", afterFirstTap);

        String afterSecondTap = TrainFinishedActivity.toggleLearnedState(afterFirstTap);
        Assert.assertEquals("true", afterSecondTap);

        Assert.assertEquals("false", TrainFinishedActivity.toggleLearnedState("True"));
    }

    @Test
    public void unlearnButtonLabelMatchesLearnedState() {
        Assert.assertEquals("Unlearn", TrainFinishedActivity.unlearnButtonLabel("true"));
        Assert.assertEquals("Unlearn", TrainFinishedActivity.unlearnButtonLabel("True"));
        Assert.assertEquals("Learn", TrainFinishedActivity.unlearnButtonLabel("false"));
        Assert.assertEquals("Learn", TrainFinishedActivity.unlearnButtonLabel(""));
        Assert.assertEquals("Learn", TrainFinishedActivity.unlearnButtonLabel(null));
    }
}
