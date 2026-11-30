package com.upse.comdatos.hamming;

import java.util.Arrays;
import java.util.Random;

public class HalfDuplexNoisyChannel {

    private final Random random;
    private boolean channelBusy;

    public HalfDuplexNoisyChannel(long seed) {
        this.random = new Random(seed);
        this.channelBusy = false;
    }

    public HalfDuplexNoisyChannel() {
        this.random = new Random();
        this.channelBusy = false;
    }

    public static class TransmissionResult {
        public final int[] transmittedBlock;
        public final int[] corruptedBlock;
        public final int injectedErrorPosition1Based;

        public TransmissionResult(int[] transmittedBlock, int[] corruptedBlock, int injectedErrorPosition1Based) {
            this.transmittedBlock = transmittedBlock;
            this.corruptedBlock = corruptedBlock;
            this.injectedErrorPosition1Based = injectedErrorPosition1Based;
        }
    }

    public TransmissionResult transmitHalfDuplexWithSingleError(int[] codeword7Bits) {
        if (codeword7Bits == null || codeword7Bits.length != 7) {
            throw new IllegalArgumentException("Se requiere un bloque de 7 bits.");
        }
        if (channelBusy) {
            throw new IllegalStateException("Canal Half-Duplex ocupado: no puede transmitir y recibir simultáneamente.");
        }

        channelBusy = true;
        int[] corrupted = Arrays.copyOf(codeword7Bits, 7);
        int errorPos1Based = random.nextInt(7) + 1; // Posición aleatoria del 1 al 7
        int idx0Based = errorPos1Based - 1;

        // Invierte 0 -> 1 o 1 -> 0
        corrupted[idx0Based] = corrupted[idx0Based] ^ 1;

        channelBusy = false;

        return new TransmissionResult(Arrays.copyOf(codeword7Bits, 7), corrupted, errorPos1Based);
    }

    public static double calculateBER(int bitErrors, int totalTransmittedBits) {
        if (totalTransmittedBits <= 0) {
            throw new IllegalArgumentException("El total de bits transmitidos debe ser mayor que 0.");
        }
        return (double) bitErrors / (double) totalTransmittedBits;
    }
}
