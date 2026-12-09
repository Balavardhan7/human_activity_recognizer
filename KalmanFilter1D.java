package com.example.harapp;

/* JADX INFO: loaded from: classes3.dex */
public class KalmanFilter1D {
    private double k;
    private double p = 1.0d;
    private double q;
    private double r;
    private double x;

    public KalmanFilter1D(double processNoise, double measurementNoise, double initialValue) {
        this.q = processNoise;
        this.r = measurementNoise;
        this.x = initialValue;
    }

    public double filter(double measurement) {
        this.p += this.q;
        this.k = this.p / (this.p + this.r);
        this.x += this.k * (measurement - this.x);
        this.p = (1.0d - this.k) * this.p;
        return this.x;
    }
}
