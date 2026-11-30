# Laboratorio Práctico: Código Hamming (7,4) y Simulación de Canal

Implementación en Java del **Código Hamming (7,4)** con paridad par, simulación de canal ruidoso **Half-Duplex**, cálculo de síndrome para corrección de errores de 1 bit, pruebas unitarias con JUnit 5 y reporte de Tasa de Error de Bit (BER).

## Estructura del Proyecto

```text
lab-hamming-7-4/
├── src/
│   ├── main/java/com/upse/comdatos/hamming/
│   │   ├── Hamming74Codec.java
│   │   ├── HalfDuplexNoisyChannel.java
│   │   └── HammingLabSimulationMain.java
│   └── test/java/com/upse/comdatos/hamming/
│       └── Hamming74CodecTest.java
├── docs/
│   └── arquitectura.md
└── README.md
