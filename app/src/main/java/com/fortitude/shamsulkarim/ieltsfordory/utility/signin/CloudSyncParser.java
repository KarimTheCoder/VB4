package com.fortitude.shamsulkarim.ieltsfordory.utility.signin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Pure JVM helper for safely extracting and validating Firebase sync fields.
 * Keeps the production Firebase schema unchanged while guarding against missing,
 * extra, non-String, or malformed values.
 */
public final class CloudSyncParser {

    public static final String KEY_NAME = "name";
    public static final String KEY_IELTS_FAV = "ieltsFavCount";
    public static final String KEY_IELTS_LEARNED = "ieltsLearnedCount";
    public static final String KEY_TOEFL_FAV = "toeflFavCount";
    public static final String KEY_TOEFL_LEARNED = "toeflLearnedCount";
    public static final String KEY_SAT_FAV = "satFavCount";
    public static final String KEY_SAT_LEARNED = "satLearnedCount";
    public static final String KEY_GRE_FAV = "greFavCount";
    public static final String KEY_GRE_LEARNED = "greLearnedCount";

    private CloudSyncParser() {
    }

    public static final class CloudSyncData {
        public final List<Integer> ieltsFav;
        public final List<Integer> ieltsLearned;
        public final List<Integer> toeflFav;
        public final List<Integer> toeflLearned;
        public final List<Integer> satFav;
        public final List<Integer> satLearned;
        public final List<Integer> greFav;
        public final List<Integer> greLearned;
        public final String userName;

        public CloudSyncData(
                List<Integer> ieltsFav,
                List<Integer> ieltsLearned,
                List<Integer> toeflFav,
                List<Integer> toeflLearned,
                List<Integer> satFav,
                List<Integer> satLearned,
                List<Integer> greFav,
                List<Integer> greLearned,
                String userName) {
            this.ieltsFav = ieltsFav;
            this.ieltsLearned = ieltsLearned;
            this.toeflFav = toeflFav;
            this.toeflLearned = toeflLearned;
            this.satFav = satFav;
            this.satLearned = satLearned;
            this.greFav = greFav;
            this.greLearned = greLearned;
            this.userName = userName;
        }

        public boolean hasAnyWordState() {
            return isNonEmpty(ieltsFav)
                    || isNonEmpty(ieltsLearned)
                    || isNonEmpty(toeflFav)
                    || isNonEmpty(toeflLearned)
                    || isNonEmpty(satFav)
                    || isNonEmpty(satLearned)
                    || isNonEmpty(greFav)
                    || isNonEmpty(greLearned);
        }

        private static boolean isNonEmpty(List<Integer> list) {
            return list != null && !list.isEmpty();
        }
    }

    public static String asString(Object raw) {
        return raw instanceof String ? (String) raw : null;
    }

    /**
     * Strictly parses a '+'-delimited bitstring of '0'/'1' flags (optional trailing '+').
     * Returns null if raw is not a String, is empty, or contains any unexpected format.
     */
    public static List<Integer> parseBitString(Object raw) {
        String value = asString(raw);
        if (value == null || value.isEmpty()) {
            return null;
        }

        List<Integer> result = new ArrayList<>((value.length() + 1) / 2);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if ((i % 2) == 0) {
                if (c == '0') {
                    result.add(0);
                } else if (c == '1') {
                    result.add(1);
                } else {
                    return null;
                }
            } else {
                if (c != '+') {
                    return null;
                }
            }
        }

        return result.isEmpty() ? null : Collections.unmodifiableList(result);
    }

    public static Integer parseIntSafe(Object raw) {
        String value = asString(raw);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static CloudSyncData fromMap(Map<String, Object> rawFields) {
        if (rawFields == null) {
            return new CloudSyncData(null, null, null, null, null, null, null, null, null);
        }

        String rawName = asString(rawFields.get(KEY_NAME));
        String trimmedName = rawName != null ? rawName.trim() : null;
        String userName = (trimmedName != null && !trimmedName.isEmpty()) ? trimmedName : null;

        return new CloudSyncData(
                parseBitString(rawFields.get(KEY_IELTS_FAV)),
                parseBitString(rawFields.get(KEY_IELTS_LEARNED)),
                parseBitString(rawFields.get(KEY_TOEFL_FAV)),
                parseBitString(rawFields.get(KEY_TOEFL_LEARNED)),
                parseBitString(rawFields.get(KEY_SAT_FAV)),
                parseBitString(rawFields.get(KEY_SAT_LEARNED)),
                parseBitString(rawFields.get(KEY_GRE_FAV)),
                parseBitString(rawFields.get(KEY_GRE_LEARNED)),
                userName);
    }
}
