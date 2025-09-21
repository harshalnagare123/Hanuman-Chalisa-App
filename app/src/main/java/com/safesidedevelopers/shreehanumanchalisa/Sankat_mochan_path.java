package com.safesidedevelopers.shreehanumanchalisa;

import static android.content.ContentValues.TAG;
import static android.os.Environment.DIRECTORY_DOWNLOADS;
import static com.safesidedevelopers.shreehanumanchalisa.Hanuman_Chalisa.downloadFile;
import static com.safesidedevelopers.shreehanumanchalisa.Hanuman_Chalisa.miliSecondsToTimer;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;


import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class Sankat_mochan_path extends AppCompatActivity {

    private TextView hanumanashtak;
    private TextView textCurrentTime4, textTotalDuration4;
    private Button play4, pause4, repeat4;
    private SeekBar Seekbar4;
    private Handler handler = new Handler();
    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;
    private boolean isPrepared = false;
    StorageReference storageReference;

    private InterstitialAd mInterstitialAd;
    private boolean isadloaded = false;

    @SuppressLint({"SourceLockedOrientationActivity", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sankat_mochan_path);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        play4 = findViewById(R.id.play4);
        pause4 = findViewById(R.id.pause4);
        repeat4= findViewById(R.id.repeat4);
        textCurrentTime4 = findViewById(R.id.starttime4);
        textTotalDuration4 = findViewById(R.id.endtime4);
        Seekbar4 = findViewById(R.id.seekbar4);

        Seekbar4.setMax(100);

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
            inputStream = getAssets().open("Hanuman_ashtak.txt");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            String text = new String(buffer);
            TextView textView = findViewById(R.id.Hanuman_ashtak);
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
        }mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

        // Set buffering update listener
        mediaPlayer.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() {
            @Override
            public void onBufferingUpdate(MediaPlayer mediaPlayer, int i) {
                Seekbar4.setSecondaryProgress(i);
            }
        });

        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                if (mediaPlayer != null) {
                    textCurrentTime4.setText(R.string.zerotime);
                    Seekbar4.setProgress(0);
                    mediaPlayer.seekTo(0);
                    updateSeekBar();
                    updater.run();
                }
            }
        });

        Seekbar4.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                SeekBar seekBar = (SeekBar) view;
                int playposition = (mediaPlayer.getDuration() / 100) * seekBar.getProgress();
                mediaPlayer.seekTo(playposition);
                textCurrentTime4.setText(miliSecondsToTimer(mediaPlayer.getCurrentPosition()));
                return false;
            }
        });

        play4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPrepared) {
                    if (!isPlaying) {
                        mediaPlayer.start();
                        isPlaying = true;
                        updateSeekBar();
                        updater.run();
                    }
                    mediaPlayer.start();
                    isPlaying = true;
                    updateSeekBar();
                    updater.run();
                } else {
                    Toast.makeText(Sankat_mochan_path.this, "Please wait for the media to be prepared.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        pause4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    handler.removeCallbacks(updater);
                    isPlaying = false;
                }
            }
        });

        repeat4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.seekTo(0);
                    updateSeekBar();
                    updater.run();
                    mediaPlayer.start();
                }
                if (isPrepared) {
                    mediaPlayer.start();
                    updateSeekBar();
                    updater.run();
                } else {
                    Toast.makeText(Sankat_mochan_path.this, "Please wait for the media to be prepared.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Check if the music file exists offline
        File musicFile = new File(getExternalFilesDir(DIRECTORY_DOWNLOADS), "Sankat Mochan Hanuman Ashtak.mp3");

        if (musicFile.exists()) {
            // Music file exists offline, play it
            playMusicOffline(musicFile);
        } else {
            // Music file does not exist offline, download it
            downloadAndPlayMusic();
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


    private Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                updateSeekBar();
                long currentDuration = mediaPlayer.getCurrentPosition();
                textCurrentTime4.setText(miliSecondsToTimer(currentDuration));
                handler.postDelayed(this, 1000);
            }
        }
    };

    private void updateSeekBar() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            int currentPosition = mediaPlayer.getCurrentPosition();
            int duration = mediaPlayer.getDuration();

            if (duration > 0) {
                Seekbar4.setProgress((int) (((float) currentPosition / duration) * 100));
            }
        }
    }

    private void downloadAndPlayMusic() {
        // Check if the music file exists offline
        File musicFile = new File(getExternalFilesDir(DIRECTORY_DOWNLOADS), "Sankat Mochan Hanuman Ashtak.mp3");

        if (musicFile.exists()) {
            // Music file exists offline, play it
            playMusicOffline(musicFile);
        } else {
            // Music file does not exist offline, download it
            downloadMusic();
        }
    }

    private void downloadMusic() {
        storageReference = FirebaseStorage.getInstance().getReference();
        StorageReference fileReference = storageReference.child("Sankat Mochan Hanuman Ashtak.mp3");

        fileReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                String url = uri.toString();
                downloadFile(Sankat_mochan_path.this, "Sankat Mochan Hanuman Ashtak", ".mp3", DIRECTORY_DOWNLOADS , url);

                streamMusic(url);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(Sankat_mochan_path.this, "Failed to get download URL.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void playMusicOffline(File musicFile) {
        try {
            mediaPlayer.reset();
            mediaPlayer.setDataSource(musicFile.getAbsolutePath());
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    mediaPlayer = mp;
                    isPrepared = true;
                    textTotalDuration4.setText(miliSecondsToTimer(mediaPlayer.getDuration()));
                    updateSeekBar();
                    updater.run();
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("MediaPlayer", "Error initializing MediaPlayer: " + e.getMessage());
        }
    }
    private void streamMusic(String url) {
        // Check if mediaPlayer is null or released
        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            initializeMediaPlayer();
        } else if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.reset();
            initializeMediaPlayer();
        } else {
            mediaPlayer.reset();
            initializeMediaPlayer();
        }

        try {
            mediaPlayer.setDataSource(url);
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("MediaPlayer", "Error initializing MediaPlayer: " + e.getMessage());
        }
    }

    private void initializeMediaPlayer() {
        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                isPrepared = true;
                textTotalDuration4.setText(miliSecondsToTimer(mediaPlayer.getDuration()));
                updateSeekBar();
                updater.run();
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (isadloaded){
            mInterstitialAd.show(Sankat_mochan_path.this);
            super.onBackPressed();
        }else {
            super.onBackPressed();
        }

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}