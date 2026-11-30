package com.upse.comdatos.hamming;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class Hamming74CodecTest {

    private final Hamming74Codec codec = new Hamming74Codec();

    @Test
    void testEncodeAndValidParity() {
        int[] data = {1, 0, 1, 1};
        int[] codeword = codec.encode(data);

        assertEquals(7, codeword.length);
        assertTrue(codec.isValidEvenParity(codeword));
        assertArrayEquals(new int[]{0, 1, 1, 0, 0, 1, 1}, codeword);
    }

    @Test
    void testSingleBitErrorDetectionAndCorrectionAllPositions() {
        int[] data = {1, 1, 0, 1};
        int[] validCodeword = codec.encode(data);

        for (int pos1Based = 1; pos1Based <= 7; pos1Based++) {
            int[] corrupted = Arrays.copyOf(validCodeword, 7);
            corrupted[pos1Based - 1] ^= 1;

            Hamming74Codec.DecodeResult result = codec.decodeAndCorrect(corrupted);

            assertEquals(pos1Based, result.errorPosition1Based);
            assertArrayEquals(validCodeword, result.correctedCodeword);
            assertArrayEquals(data, result.dataBits);
        }
    }

    @Test
    void testNoErrorSyndromeIsZero() {
        int[] codeword = codec.encode(new int[]{0, 1, 0, 1});
        Hamming74Codec.DecodeResult result = codec.decodeAndCorrect(codeword);

        assertEquals(0, result.errorPosition1Based);
        assertArrayEquals(new int[]{0, 0, 0}, result.syndrome);
        assertArrayEquals(new int[]{0, 1, 0, 1}, result.dataBits);
    }

    @Test
    void testBerCalculation() {
        assertEquals(0.25, HalfDuplexNoisyChannel.calculateBER(2, 8), 1e-9);
        assertEquals(0.0, HalfDuplexNoisyChannel.calculateBER(0, 28), 1e-9);
    }
}
