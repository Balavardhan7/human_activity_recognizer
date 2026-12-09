# human_activity_recognizer
developed a android app that recognizes the task that you are preforming right now (sitting,standing,walking,running,climbing stairs, descending stairs)
# Real-Time Human Activity Recognition (HAR) — Android Sensor App

A real-time Human Activity Recognition (HAR) Android application and machine learning pipeline built using **Java**, **XML**, **1D Kalman Filtering**, and a **Support Vector Machine (SVM)** classifier trained on personally recorded smartphone inertial data.

> **Repository Note:** This repository contains the Android source code and signal-processing/classification pipeline. The installable Android application package (`.apk`) is available under **[Releases](../../releases)**.

---

## Target Activity Classes

| Label | Activity | Description |
| :--- | :--- | :--- |
| `0` | **Sitting / Standing** | Stationary posture (sitting or standing still) |
| `1` | **Walking** | Walking on a flat surface |
| `2` | **Going Upstairs** | Climbing up a staircase |
| `3` | **Going Downstairs** | Descending a staircase |

---

## System Architecture & Pipeline

```text
[TYPE_LINEAR_ACCELERATION (~25 Hz)] ──▶ [KalmanFilter1D (X, Y, Z)] ──▶ [2s Sliding Window (50 samples)] ──▶ [12 Statistical Features] ──▶ [StandardScaler + SVM Rules] ──▶ [Real-Time Android UI]
