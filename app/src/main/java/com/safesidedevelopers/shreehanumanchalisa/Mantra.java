package com.safesidedevelopers.shreehanumanchalisa;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;


import java.io.IOException;
import java.io.InputStream;

public class Mantra extends AppCompatActivity {

    private TextView Mantra;

    private InterstitialAd mInterstitialAd;
    private boolean isadloaded = false;

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mantra);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {}
        });

        // Check if the user is a prime user by using the static variable
        if (MainActivity.isPrimeUser) {
            // Disable ads for prime users
            Log.d("AdStatus", "Prime user, ads disabled.");
        } else {
            // Show ads for non-prime users
            Log.d("AdStatus", "Non-prime user, ads enabled.");
            showAds();
        }




        InputStream inputStream = null;
        try {
            inputStream = getAssets().open("mantra.txt");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            String text = new String(buffer);
            TextView textView = findViewById(R.id.mantra);
            textView.setText(text);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void showAds() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,"interstitial_ad_id", adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitialAd = interstitialAd;
                isadloaded = true;
                Log.i(TAG, "onAdLoaded");
            }

            @Override public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                // Handle the errorLog.d(TAG, loadAdError.toString());mInterstitialAd = null;
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (isadloaded){
            mInterstitialAd.show(Mantra.this);
            super.onBackPressed();
        }else {
            super.onBackPressed();
        }

    }

}