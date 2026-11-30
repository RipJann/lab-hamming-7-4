package com.upse.comdatos.hamming;

import java.util.Arrays;

public class HammingLabSimulationMain {

    public static void main(String[] args) {
        Hamming74Codec codec = new Hamming74Codec();
        HalfDuplexNoisyChannel channel = new HalfDuplexNoisyChannel(42L);

        int[][] sampleMessages = {
            {1, 0, 1, 1},
            {0, 1, 1, 0},
            {1, 1, 0, 0},
            {0, 0, 0, 1}
        };

        int totalBits = 0;
        int rawBitErrors = 0;
        int residualBitErrorsAfterCorrection = 0;

        System.out.println("=== SIMULACIÓN HAMMING (7,4) EN CANAL HALF-DUPLEX ===");
        for (int i = 0; i < sampleMessages.length; i++) {
            int[] msg = sampleMessages[i];
            int[] encoded = codec.encode(msg);
            HalfDuplexNoisyChannel.TransmissionResult tx = channel.transmitHalfDuplexWithSingleError(encoded);
            Hamming74Codec.DecodeResult rx = codec.decodeAndCorrect(tx.corruptedBlock);

            totalBits += 7;
            rawBitErrors += countDifferences(tx.transmittedBlock, tx.corruptedBlock);
            residualBitErrorsAfterCorrection += countDifferences(tx.transmittedBlock, rx.correctedCodeword);

            System.out.printf(
                "Trama %d | Datos: %s | Codificado: %s | Error inyectado en pos: %d | Corrupto: %s | Síndrome: %s | Error detectado en pos: %d | Corregido: %s | Datos rec.: %s%n",
                i + 1,
                Arrays.toString(msg),
                Arrays.toString(encoded),
                tx.injectedErrorPosition1Based,
                Arrays.toString(tx.corruptedBlock),
                Arrays.toString(rx.syndrome),
                rx.errorPosition1Based,
                Arrays.toString(rx.correctedCodeword),
                Arrays.toString(rx.dataBits)
            );
        }

        double berSinCorreccion = HalfDuplexNoisyChannel.calculateBER(rawBitErrors, totalBits);
        double berConCorreccion = HalfDuplexNoisyChannel.calculateBER(residualBitErrorsAfterCorrection, totalBits);

        System.out.println("\n--- REPORTE DE TASA DE ERROR DE BIT (BER) ---");
        System.out.println("Total de bits transmitidos: " + totalBits);
        System.out.println("BER antes de decodificar/corregir: " + berSinCorreccion);
        System.out.println("BER después de decodificar/corregir: " + berConCorreccion);
    }

    private static int countDifferences(int[] a, int[] b) {
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) {
                diff++;
            }
        }
        return diff;
    }
}
