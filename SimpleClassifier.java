package com.example.harapp;

/* JADX INFO: loaded from: classes3.dex */
public class SimpleClassifier {
    public int classify(float[] features) {
        float stdX = features[1];
        float stdY = features[5];
        float stdZ = features[9];
        float meanZ = features[8];
        float totalMovement = stdX + stdY + stdZ;
        if (totalMovement < 0.5f) {
            return 0;
        }
        if (totalMovement < 2.5f) {
            return 1;
        }
        if (meanZ > 0.3f) {
            return 2;
        }
        if (meanZ >= -0.3f) {
            return 1;
        }
        return 3;
    }
}
