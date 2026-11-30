package com.upse.comdatos.hamming;

import java.util.Arrays;

public class Hamming74Codec {

    public int[] encode(int[] data4Bits) {
        validateBitArray(data4Bits, 4, "La palabra de datos debe tener exactamente 4 bits.");

        int d1 = data4Bits[0];
        int d2 = data4Bits[1];
        int d3 = data4Bits[2];
        int d4 = data4Bits[3];

        int p1 = d1 ^ d2 ^ d4; // Posiciones 1, 3, 5, 7
        int p2 = d1 ^ d3 ^ d4; // Posiciones 2, 3, 6, 7
        int p4 = d2 ^ d3 ^ d4; // Posiciones 4, 5, 6, 7

        int[] codeword = new int[]{p1, p2, d1, p4, d2, d3, d4};
        if (!isValidEvenParity(codeword)) {
            throw new IllegalStateException("Error interno al validar la paridad de los grupos.");
        }
        return codeword;
    }

    public boolean isValidEvenParity(int[] codeword7Bits) {
        validateBitArray(codeword7Bits, 7, "La palabra código debe tener exactamente 7 bits.");
        int[] syndrome = calculateSyndrome(codeword7Bits);
        return syndrome[0] == 0 && syndrome[1] == 0 && syndrome[2] == 0;
    }

    public int[] calculateSyndrome(int[] received7Bits) {
        validateBitArray(received7Bits, 7, "El bloque recibido debe tener exactamente 7 bits.");

        int b1 = received7Bits[0];
        int b2 = received7Bits[1];
        int b3 = received7Bits[2];
        int b4 = received7Bits[3];
        int b5 = received7Bits[4];
        int b6 = received7Bits[5];
        int b7 = received7Bits[6];

        int s1 = b1 ^ b3 ^ b5 ^ b7;
        int s2 = b2 ^ b3 ^ b6 ^ b7;
        int s4 = b4 ^ b5 ^ b6 ^ b7;

        return new int[]{s1, s2, s4};
    }

    public int getErrorPosition(int[] syndrome) {
        if (syndrome == null || syndrome.length != 3) {
            throw new IllegalArgumentException("El síndrome debe tener 3 bits [s1, s2, s4].");
        }
        return syndrome[0] * 1 + syndrome[1] * 2 + syndrome[2] * 4;
    }

    public DecodeResult decodeAndCorrect(int[] received7Bits) {
        validateBitArray(received7Bits, 7, "El bloque recibido debe tener exactamente 7 bits.");

        int[] corrected = Arrays.copyOf(received7Bits, 7);
        int[] syndrome = calculateSyndrome(received7Bits);
        int errorPos1Based = getErrorPosition(syndrome);

        if (errorPos1Based >= 1 && errorPos1Based <= 7) {
            int idx0Based = errorPos1Based - 1;
            corrected[idx0Based] = corrected[idx0Based] ^ 1;
        }

        int[] recoveredData = new int[]{
            corrected[2], // d1
            corrected[4], // d2
            corrected[5], // d3
            corrected[6]  // d4
        };

        return new DecodeResult(corrected, recoveredData, syndrome, errorPos1Based);
    }

    private void validateBitArray(int[] bits, int expectedLength, String message) {
        if (bits == null || bits.length != expectedLength) {
            throw new IllegalArgumentException(message);
        }
        for (int bit : bits) {
            if (bit != 0 && bit != 1) {
                throw new IllegalArgumentException("Todos los elementos deben ser 0 o 1.");
            }
        }
    }

    public static class DecodeResult {
        public final int[] correctedCodeword;
        public final int[] dataBits;
        public final int[] syndrome;
        public final int errorPosition1Based;

        public DecodeResult(int[] correctedCodeword, int[] dataBits, int[] syndrome, int errorPosition1Based) {
            this.correctedCodeword = correctedCodeword;
            this.dataBits = dataBits;
            this.syndrome = syndrome;
            this.errorPosition1Based = errorPosition1Based;
        }
    }
}
