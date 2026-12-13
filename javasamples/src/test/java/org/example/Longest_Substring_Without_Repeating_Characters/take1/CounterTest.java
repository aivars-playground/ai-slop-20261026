package org.example.Longest_Substring_Without_Repeating_Characters.take1;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class CounterTest {

    @Test
    void emptyString() {
        assertThat(Counter.maxSubstringHeterogramLength("")).isEqualTo(0);
    }

    @Test
    void one() {
        assertThat(Counter.maxSubstringHeterogramLength("a")).isEqualTo(1);
    }

    @Test
    void allTheSame() {
        assertThat(Counter.maxSubstringHeterogramLength("aaaaa")).isEqualTo(1);
    }

    @Test
    void firstTwo() {
        assertThat(Counter.maxSubstringHeterogramLength("ab")).isEqualTo(2);
    }

    @Test
    void ignoringFirstNextTwo() {
        assertThat(Counter.maxSubstringHeterogramLength("aab")).isEqualTo(2);
    }

    @Test
    void ignoringFirstTwoNextThree() {
        assertThat(Counter.maxSubstringHeterogramLength("aabac")).isEqualTo(3);
    }

    @Test
    void repeatedThree() {
        assertThat(Counter.maxSubstringHeterogramLength("abcabc")).isEqualTo(3);
    }

    @Test
    void maxAscii() {
        assertThat(Counter.maxSubstringHeterogramLength(" !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~")).isEqualTo(95);
    }

    @Test
    void largeInput() {
        assertThat(Counter.maxSubstringHeterogramLength("abcdefghijklmnopqrstuvwxyz".repeat(2000) )).isEqualTo(26);
    }
}