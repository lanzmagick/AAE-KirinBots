package com.lanzmagick.aae;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class AudioEnhancerTest {
    @Test
    public void offPresetProducesNoFilters() {
        assertTrue(AudioEnhancer.buildFilters(AudioEnhancer.Preset.OFF).isEmpty());
        assertEquals("", AudioEnhancer.buildFilterGraph(AudioEnhancer.Preset.OFF));
    }

    @Test
    public void presetsProduceDeterministicSafeFilterLists() {
        for (AudioEnhancer.Preset preset : AudioEnhancer.Preset.values()) {
            List<String> filters = AudioEnhancer.buildFilters(preset);
            for (String filter : filters) {
                assertFalse(filter.trim().isEmpty());
                assertTrue(
                        "Unexpected AAE filter: " + filter,
                        AudioEnhancer.isSupportedFilter(filter)
                );
            }
            assertThrows(UnsupportedOperationException.class, () -> filters.add("volume=10"));
        }

        assertEquals(6, AudioEnhancer.buildFilters(AudioEnhancer.Preset.BALANCED).size());
        assertEquals(6, AudioEnhancer.buildFilters(AudioEnhancer.Preset.CLARITY).size());
        assertEquals(6, AudioEnhancer.buildFilters(AudioEnhancer.Preset.DYNAMIC).size());
    }

    @Test
    public void filterGraphJoinsOnlyWithCommaSeparators() {
        String graph = AudioEnhancer.buildFilterGraph(AudioEnhancer.Preset.CLARITY);

        assertTrue(graph.startsWith("highpass=f=35:p=2,"));
        assertTrue(graph.contains(",acompressor="));
        assertTrue(graph.endsWith("alimiter=limit=0.94:attack=5:release=60:level=false"));
    }

    @Test
    public void appendingPreservesHostFiltersAndDoesNotMutateInput() {
        List<String> original = new ArrayList<>(Arrays.asList(
                "equalizer=f=100:t=o:w=2:g=2",
                "volume=1.0"
        ));

        List<String> combined = AudioEnhancer.appendFilters(original, AudioEnhancer.Preset.BALANCED);

        assertEquals(2, original.size());
        assertNotSame(original, combined);
        assertEquals(original.get(0), combined.get(0));
        assertEquals(original.get(1), combined.get(1));
        assertEquals(
                AudioEnhancer.buildFilters(AudioEnhancer.Preset.BALANCED),
                combined.subList(2, combined.size())
        );
        assertThrows(UnsupportedOperationException.class, () -> combined.add("volume=1.1"));
    }

    @Test
    public void offPresetLeavesHostFiltersUnchanged() {
        List<String> original = Collections.singletonList("volume=0.8");

        assertEquals(
                original,
                AudioEnhancer.appendFilters(original, AudioEnhancer.Preset.OFF)
        );
    }

    @Test
    public void appendRejectsNullAndBlankHostFilters() {
        assertThrows(
                NullPointerException.class,
                () -> AudioEnhancer.appendFilters(null, AudioEnhancer.Preset.BALANCED)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> AudioEnhancer.appendFilters(
                        Collections.singletonList(" "),
                        AudioEnhancer.Preset.BALANCED
                )
        );
    }

    @Test
    public void filterAllowListRejectsArbitraryAndNullExpressions() {
        assertFalse(AudioEnhancer.isSupportedFilter(null));
        assertFalse(AudioEnhancer.isSupportedFilter("volume=100"));
        assertFalse(AudioEnhancer.isSupportedFilter("anull"));
        assertFalse(AudioEnhancer.isSupportedFilter("highpass=f=999999"));
        assertTrue(AudioEnhancer.isSupportedFilter("alimiter=limit=0.95:attack=5:release=60:level=false"));
    }

    @Test
    public void supportedPresetSetIsImmutableAndComplete() {
        assertEquals(AudioEnhancer.Preset.values().length, AudioEnhancer.supportedPresets().size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> AudioEnhancer.supportedPresets().clear()
        );
    }

    @Test
    public void nullPresetIsRejected() {
        assertThrows(NullPointerException.class, () -> AudioEnhancer.buildFilters(null));
        assertThrows(NullPointerException.class, () -> AudioEnhancer.buildFilterGraph(null));
    }
}
