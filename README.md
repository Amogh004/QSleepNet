# 💤 QSleepNet – Lightweight Deep Learning Model for EEG-Based Sleep Stage Classification

QSleepNet is a lightweight deep learning system designed for **automatic sleep stage classification** using single-channel EEG signals.  
Built using **TensorFlow** and optimized through **TensorFlow Lite full-integer quantization**, QSleepNet enables **real-time sleep stage prediction on mobile devices**, making clinical-grade sleep monitoring accessible to everyone.

This project includes:

✔️ Deep learning pipeline (CNN)  
✔️ Preprocessing + training scripts  
✔️ Full-integer TFLite quantization  
✔️ Android app for real-time inference  
✔️ ~90% accuracy on Sleep-EDF Expanded dataset  

---

## 🌟 Features

- Single-channel EEG classification (Fpz-Cz)  
- Sleep stages: **Wake**, **NREM (N1+N2+N3)**, **REM**  
- Custom lightweight CNN optimized for mobile  
- INT8 quantized TFLite model (**< 100 KB**)  
- Fast inference (~200 ms per epoch on Android)  
- End-to-end pipeline: preprocessing → training → quantization → mobile deployment  
- Compatible with wearables or offline EEG recordings  

---

## 📊 Dataset

We use the **Sleep-EDF Expanded** dataset (PhysioNet).

- Sampling rate: **100 Hz**  
- EEG channel used: **Fpz-Cz**  
- Epoch length: **30 seconds (3000 samples)**  
- Labels consolidated into 3 classes:  
  - Wake  
  - NREM (N1, N2, N3)  
  - REM  

---

## 🔧 Preprocessing Steps

1. Bandpass filtering (0.5–45 Hz)  
2. Normalization (zero mean, unit variance)  
3. Segmenting EEG into 30-second epochs  
4. Reshaping to input shape: `(3000, 1)`  

---

## 🧠 Model Architecture

A compact **1D-CNN** designed for temporal EEG analysis:

- 1D Convolution layers (ReLU)  
- Batch Normalization  
- MaxPooling  
- Dropout layers  
- Dense layers  
- Softmax output layer (3 classes)

Optimized for **accuracy**, **speed**, and **low memory footprint**.

---

## 📈 Model Performance

| Metric | Value |
|--------|-------|
| **Training Accuracy** | 92.22% |
| **Validation Accuracy** | 91.16% |
| **Test Accuracy (FP32)** | 91% |
| **Quantized Model Accuracy (INT8)** | 89.4% |
| **Model Size (FP32)** | 852 KB |
| **Model Size (INT8)** | 81 KB |
| **Inference Time (Android)** | ~200 ms per epoch |

---

## 🔽 TFLite Quantization

We use **full-integer post-training quantization**, which provides:

- 10× smaller model  
- Minimal accuracy drop (<2%)  
- Faster inference on mobile devices  

### Quantization Steps

1. Export Keras `.h5` model  
2. Create representative dataset  
3. Convert to `.tflite` using TFLite Converter  
4. Validate using TFLite Interpreter  

---

## 📱 Android Application

The QSleepNet Android App supports:

- Uploading EEG CSV files  
- Running on-device inference using the INT8 TFLite model  
- Real-time sleep stage visualization  
- Sleep trend graphs  

### ⏱ Performance (Mobile)

| Component | Time |
|----------|------|
| Load & preprocess 60 MB CSV | ~35 sec |
| Classify 841 epochs | ~8–10 sec |

---

## 🧪 Results Summary

- Quantized model preserves **94% agreement** with FP32 model  
- TFLite model size **< 100 KB**, ideal for mobile deployment  
- Works in **real-time** for on-device EEG classification  
- Suitable for **wearable** and consumer sleep-monitoring applications  

---

## 🙌 Contributors

- Atharva Bhatkande  
- **Amogh Kulkarni**  
- Aarya Ningaraddiyavar  
- Anika Malige  
- Guide: **Dr. Niranjan Muchandi**

---

## ⭐ Support

If you find this project useful, please ⭐ **star the repository**!
