package com.example.assignment2;

import android.os.Parcel;
import android.os.Parcelable;

public class SensorData implements Parcelable {
    private float[] values;

    public SensorData(float[] values) {
        this.values = values;
    }

    public float[] getValues() {
        return values;
    }

    protected SensorData(Parcel in) {
        values = in.createFloatArray();
    }

    public static final Creator<SensorData> CREATOR = new Creator<SensorData>() {
        @Override
        public SensorData createFromParcel(Parcel in) {
            return new SensorData(in);
        }

        @Override
        public SensorData[] newArray(int size) {
            return new SensorData[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeFloatArray(values);
    }
}

