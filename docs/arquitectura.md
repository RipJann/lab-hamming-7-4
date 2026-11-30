# Documentación Técnica de Arquitectura — Código Hamming (7,4)

## 1. Descripción General
El sistema implementa un mecanismo de control y corrección de errores hacia adelante (**FEC**, *Forward Error Correction*) mediante el **Código Hamming (7,4)** con paridad par, acoplado a un simulador de enlace físico **Half-Duplex** con inyección controlada de ruido de un solo bit.

## 2. Arquitectura Modular

| Módulo / Clase | Responsabilidad Principal | Entradas | Salidas |
| :--- | :--- | :--- | :--- |
| `Hamming74Codec` (Codificador) | Calcula los bits de paridad $p_1, p_2, p_4$ en posiciones 1, 2 y 4, ensambla la palabra código de 7 bits y valida la paridad de cada grupo. | Vector de datos $k = 4$ bits $[d_1, d_2, d_3, d_4]$ | Palabra código $n = 7$ bits $[p_1, p_2, d_1, p_4, d_2, d_3, d_4]$ |
| `HalfDuplexNoisyChannel` (Canal Ruidoso) | Simula transmisión unidireccional por turnos (*Half-Duplex*), altera exactamente 1 bit aleatorio mediante operación XOR (`bit ^ 1`) y calcula la métrica BER. | Palabra código de 7 bits | Bloque corrupto de 7 bits + posición alterada (1–7) |
| `Hamming74Codec` (Decodificador) | Calcula el vector síndrome $S = (s_1, s_2, s_4)$, determina la posición exacta del fallo en base decimal y corrige el bit alterado. | Bloque recibido de 7 bits | Palabra corregida de 7 bits + datos recuperados de 4 bits |
| `HammingLabSimulationMain` | Orquesta el flujo extremo a extremo (TX $\rightarrow$ Canal $\rightarrow$ RX) y emite el reporte comparativo de Tasa de Error de Bit (BER). | Conjunto de tramas de prueba | Trazas por trama y reporte BER |

## 3. Distribución de Bits y Cálculo de Síndrome (Paridad Par)

* **Posiciones de paridad ($r = 3$):**
  * Posición 1 ($p_1$): cubre posiciones `1, 3, 5, 7` $\rightarrow p_1 = d_1 \oplus d_2 \oplus d_4$
  * Posición 2 ($p_2$): cubre posiciones `2, 3, 6, 7` $\rightarrow p_2 = d_1 \oplus d_3 \oplus d_4$
  * Posición 4 ($p_4$): cubre posiciones `4, 5, 6, 7` $\rightarrow p_4 = d_2 \oplus d_3 \oplus d_4$
* **Localización de error:** El índice del bit corrupto se obtiene como $\text{Posición} = s_1 \cdot 1 + s_2 \cdot 2 + s_4 \cdot 4$. Si el resultado es `0`, la trama se considera libre de errores de 1 bit.

## 4. Reporte de Tasa de Error de Bit (BER)

$$\text{BER} = \frac{\text{Número de bits erróneos}}{\text{Total de bits transmitidos}}$$

* **Sin corrección Hamming (en canal con 1 error por bloque de 7 bits):** $\text{BER} = \frac{1}{7} \approx 0.142857$ ($14.29\%$).
* **Con decodificación y corrección Hamming (7,4):** $\text{BER} = \frac{0}{7} = 0.0$ ($0\%$) ante errores simples por bloque.
