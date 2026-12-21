package com.fortitude.shamsulkarim.ieltsfordory.utility.signin;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CloudSyncParserTest {

    @Test
    public void fromMapMapsFullValidPayload() {
        Map<String, Object> raw = new HashMap<>();
        raw.put(CloudSyncParser.KEY_IELTS_FAV, "1+0+1+");
        raw.put(CloudSyncParser.KEY_IELTS_LEARNED, "0+1+0+");
        raw.put(CloudSyncParser.KEY_TOEFL_FAV, "1+1+");
        raw.put(CloudSyncParser.KEY_TOEFL_LEARNED, "0+0+");
        raw.put(CloudSyncParser.KEY_SAT_FAV, "1+");
        raw.put(CloudSyncParser.KEY_SAT_LEARNED, "0+");
        raw.put(CloudSyncParser.KEY_GRE_FAV, "1+0");
        raw.put(CloudSyncParser.KEY_GRE_LEARNED, "0+1");
        raw.put(CloudSyncParser.KEY_NAME, "  Alex  ");

        CloudSyncParser.CloudSyncData data = CloudSyncParser.fromMap(raw);

        assertTrue(data.hasAnyWordState());
        assertEquals(Arrays.asList(1, 0, 1), data.ieltsFav);
        assertEquals(Arrays.asList(0, 1, 0), data.ieltsLearned);
        assertEquals(Arrays.asList(1, 1), data.toeflFav);
        assertEquals(Arrays.asList(0, 0), data.toeflLearned);
        assertEquals(Collections.singletonList(1), data.satFav);
        assertEquals(Collections.singletonList(0), data.satLearned);
        assertEquals(Arrays.asList(1, 0), data.greFav);
        assertEquals(Arrays.asList(0, 1), data.greLearned);
        assertEquals("Alex", data.userName);
    }

    @Test
    public void parseBitStringHandlesOptionalTrailingPlusAndSingleElement() {
        assertEquals(Arrays.asList(1, 0, 1), CloudSyncParser.parseBitString("1+0+1+"));
        assertEquals(Arrays.asList(1, 0, 1), CloudSyncParser.parseBitString("1+0+1"));
        assertEquals(Collections.singletonList(1), CloudSyncParser.parseBitString("1"));
        assertEquals(Collections.singletonList(0), CloudSyncParser.parseBitString("0+"));
    }

    @Test
    public void fromMapHandlesNullAndEmptyMap() {
        CloudSyncParser.CloudSyncData fromNull = CloudSyncParser.fromMap(null);
        assertFalse(fromNull.hasAnyWordState());
        assertNull(fromNull.ieltsFav);
        assertNull(fromNull.userName);

        CloudSyncParser.CloudSyncData fromEmpty = CloudSyncParser.fromMap(Collections.emptyMap());
        assertFalse(fromEmpty.hasAnyWordState());
        assertNull(fromEmpty.greLearned);
        assertNull(fromEmpty.userName);
    }

    @Test
    public void fromMapSupportsPartialPayload() {
        Map<String, Object> raw = new HashMap<>();
        raw.put(CloudSyncParser.KEY_IELTS_LEARNED, "1+0+");
        raw.put(CloudSyncParser.KEY_NAME, "Sam");

        CloudSyncParser.CloudSyncData data = CloudSyncParser.fromMap(raw);

        assertTrue(data.hasAnyWordState());
        assertEquals(Arrays.asList(1, 0), data.ieltsLearned);
        assertEquals("Sam", data.userName);
        assertNull(data.ieltsFav);
        assertNull(data.toeflFav);
        assertNull(data.toeflLearned);
        assertNull(data.satFav);
        assertNull(data.satLearned);
        assertNull(data.greFav);
        assertNull(data.greLearned);
    }

    @Test
    public void fromMapIgnoresExtraKeysWithoutShifting() {
        Map<String, Object> raw = new HashMap<>();
        raw.put("extraKey1", "1+1+");
        raw.put("extraKey2", 42L);
        raw.put("extraKey3", Collections.singletonMap("nested", true));
        raw.put(CloudSyncParser.KEY_IELTS_FAV, "1+0+");
        raw.put(CloudSyncParser.KEY_IELTS_LEARNED, "0+1+");
        raw.put(CloudSyncParser.KEY_TOEFL_FAV, "1+");
        raw.put(CloudSyncParser.KEY_TOEFL_LEARNED, "0+");
        raw.put(CloudSyncParser.KEY_SAT_FAV, "1+1+");
        raw.put(CloudSyncParser.KEY_SAT_LEARNED, "0+0+");
        raw.put(CloudSyncParser.KEY_GRE_FAV, "1+");
        raw.put(CloudSyncParser.KEY_GRE_LEARNED, "0+");
        raw.put(CloudSyncParser.KEY_NAME, "Pat");

        CloudSyncParser.CloudSyncData data = CloudSyncParser.fromMap(raw);

        assertTrue(data.hasAnyWordState());
        assertEquals(Arrays.asList(1, 0), data.ieltsFav);
        assertEquals(Arrays.asList(0, 1), data.ieltsLearned);
        assertEquals(Collections.singletonList(1), data.toeflFav);
        assertEquals(Collections.singletonList(0), data.toeflLearned);
        assertEquals(Arrays.asList(1, 1), data.satFav);
        assertEquals(Arrays.asList(0, 0), data.satLearned);
        assertEquals(Collections.singletonList(1), data.greFav);
        assertEquals(Collections.singletonList(0), data.greLearned);
        assertEquals("Pat", data.userName);
    }

    @Test
    public void fromMapHandlesNonStringValuesSafely() {
        Map<String, Object> raw = new HashMap<>();
        raw.put(CloudSyncParser.KEY_IELTS_FAV, 123L);
        raw.put(CloudSyncParser.KEY_IELTS_LEARNED, Boolean.TRUE);
        raw.put(CloudSyncParser.KEY_TOEFL_FAV, Collections.singletonMap("a", "b"));
        raw.put(CloudSyncParser.KEY_TOEFL_LEARNED, Arrays.asList(1, 0));
        raw.put(CloudSyncParser.KEY_NAME, 999L);

        CloudSyncParser.CloudSyncData data = CloudSyncParser.fromMap(raw);

        assertFalse(data.hasAnyWordState());
        assertNull(data.ieltsFav);
        assertNull(data.ieltsLearned);
        assertNull(data.toeflFav);
        assertNull(data.toeflLearned);
        assertNull(data.userName);
    }

    @Test
    public void parseBitStringRejectsMalformedValues() {
        String[] invalid = {"", "+", "1++0", "1+2+0+", "abc", "1 0 1", "101", "+1+0"};
        for (String value : invalid) {
            assertNull("Expected null for: " + value, CloudSyncParser.parseBitString(value));
        }
        assertNull(CloudSyncParser.parseBitString(null));
        assertNull(CloudSyncParser.parseBitString(101L));
    }

    @Test
    public void fromMapWithOnlyNameHasNoWordState() {
        Map<String, Object> raw = new HashMap<>();
        raw.put(CloudSyncParser.KEY_NAME, "   ");
        CloudSyncParser.CloudSyncData blankName = CloudSyncParser.fromMap(raw);
        assertFalse(blankName.hasAnyWordState());
        assertNull(blankName.userName);

        raw.put(CloudSyncParser.KEY_NAME, "Jordan");
        CloudSyncParser.CloudSyncData validNameOnly = CloudSyncParser.fromMap(raw);
        assertFalse(validNameOnly.hasAnyWordState());
        assertEquals("Jordan", validNameOnly.userName);
    }

    @Test
    public void parseIntSafeHandlesValidAndInvalidInputs() {
        assertEquals(Integer.valueOf(42), CloudSyncParser.parseIntSafe("42"));
        assertEquals(Integer.valueOf(7), CloudSyncParser.parseIntSafe("  7  "));
        assertEquals(Integer.valueOf(-3), CloudSyncParser.parseIntSafe("-3"));
        assertNull(CloudSyncParser.parseIntSafe("not-a-number"));
        assertNull(CloudSyncParser.parseIntSafe("1+0+"));
        assertNull(CloudSyncParser.parseIntSafe(""));
        assertNull(CloudSyncParser.parseIntSafe("   "));
        assertNull(CloudSyncParser.parseIntSafe(null));
        assertNull(CloudSyncParser.parseIntSafe(42L));
        assertNull(CloudSyncParser.parseIntSafe(Boolean.FALSE));
    }
}
