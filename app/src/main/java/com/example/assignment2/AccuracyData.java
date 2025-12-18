package com.example.assignment2;

import android.os.Parcel;
import android.os.Parcelable;

public class AccuracyData implements Parcelable {
    private int accuracy;

    public AccuracyData(int accuracy) {
        this.accuracy = accuracy;
    }

    public int getAccuracy() {
        return accuracy;
    }

    protected AccuracyData(Parcel in) {
        accuracy = in.readInt();
    }

    public static final Creator<AccuracyData> CREATOR = new Creator<AccuracyData>() {
        @Override
        public AccuracyData createFromParcel(Parcel in) {
            return new AccuracyData(in);
        }

        @Override
        public AccuracyData[] newArray(int size) {
            return new AccuracyData[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(accuracy);
    }
}

