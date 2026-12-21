package com.fortitude.shamsulkarim.ieltsfordory.ui;

import org.junit.Assert;
import org.junit.Test;

public class MainActivityTest {

    @Test
    public void selectsDefaultTabOnFreshLaunch() {
        Assert.assertTrue(MainActivity.shouldSelectDefaultTab(false, false));
        Assert.assertTrue(MainActivity.shouldSelectDefaultTab(false, true));
    }

    @Test
    public void keepsRestoredTabOnRecreationWhenFragmentExists() {
        Assert.assertFalse(MainActivity.shouldSelectDefaultTab(true, true));
    }

    @Test
    public void selectsDefaultTabOnRecreationIfFragmentMissing() {
        Assert.assertTrue(MainActivity.shouldSelectDefaultTab(true, false));
    }
}
