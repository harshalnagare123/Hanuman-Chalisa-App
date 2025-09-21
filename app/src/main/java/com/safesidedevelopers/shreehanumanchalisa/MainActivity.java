package com.safesidedevelopers.shreehanumanchalisa;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultCaller;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
//import com.google.android.ads.nativetemplates.NativeTemplateStyle;
//import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.revenuecat.purchases.CustomerInfo;
import com.revenuecat.purchases.EntitlementInfo;
import com.revenuecat.purchases.Purchases;
import com.revenuecat.purchases.PurchasesConfiguration;
import com.revenuecat.purchases.PurchasesError;
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback;
import com.revenuecat.purchases.ui.revenuecatui.activity.PaywallActivityLauncher;
import com.revenuecat.purchases.ui.revenuecatui.activity.PaywallResult;
import com.revenuecat.purchases.ui.revenuecatui.activity.PaywallResultHandler;

public class MainActivity extends AppCompatActivity implements PaywallResultHandler {

    private static final String REQUIRED_ENTITLEMENT_IDENTIFIER = "prime"; // Replace with your entitlement ID
    public static boolean isPrimeUser = false;
    private PaywallActivityLauncher launcher;
    private CardView cardView1, cardView2, cardView3, cardView4, cardView5, cardView6;
    private FirebaseAnalytics mFirebaseAnalytics;
    private InterstitialAd mInterstitialAd;
    private boolean isAdLoaded = false;

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        // Initialize UI elements
        cardView1 = findViewById(R.id.card1);
        cardView2 = findViewById(R.id.card2);
        cardView3 = findViewById(R.id.card3);
        cardView4 = findViewById(R.id.card4);
        cardView5 = findViewById(R.id.card5);
        cardView6 = findViewById(R.id.card6);

        ImageView profileImage = findViewById(R.id.profile_image);
        ImageView noAdsImage = findViewById(R.id.premium_icon);

        // Set up profile image click
        profileImage.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserProfileActivity.class);
            startActivity(intent);
        });

        // Set up paywall for premium users
        noAdsImage.setOnClickListener(v -> launchPaywallActivity());

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);

        // Google Sign-In
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        String userEmail = (account != null) ? account.getEmail() : "guest_user";

        // Configure RevenueCat
        Purchases.configure(new PurchasesConfiguration.Builder(this, "revenuecat_api_key")
                .appUserID(userEmail)
                .build());

        // Initialize PaywallActivityLauncher
        launcher = new PaywallActivityLauncher((ActivityResultCaller) this, this);

        // Launch paywall if needed
        launchPaywallActivity();

        // Update UI with Google profile info
        updateUI(account, profileImage);

        // Check prime status using RevenueCat
        checkPrimeStatus(userEmail);

        // Initialize AdMob and load ads
        MobileAds.initialize(this, initializationStatus -> {});

        if (isPrimeUser) {
            Log.d("AdStatus", "Prime user, ads disabled.");
            noAdsImage.setVisibility(View.INVISIBLE);  // Hide the "No Ads" icon for prime users
        } else {
            Log.d("AdStatus", "Non-prime user, ads enabled.");
//             showAds(); // Uncomment to enable ads
        }

        // Card click actions
        setupCardClicks();
    }

//    private void showAds() {
//        AdLoader adLoader = new AdLoader.Builder(this, "Native_Ad_id")
//                .forNativeAd(nativeAd -> {
//                    NativeTemplateStyle style = new NativeTemplateStyle.Builder().build();
//                    TemplateView templateView = findViewById(R.id.nativeAdTemplate);
//                    templateView.setStyles(style);
//                    templateView.setVisibility(View.VISIBLE);
//                    templateView.setNativeAd(nativeAd);
//                })
//                .build();
//        adLoader.loadAd(new AdRequest.Builder().build());
//
//        AdRequest adRequest = new AdRequest.Builder().build();
//        InterstitialAd.load(this, "interstitial_ad_id", adRequest, new InterstitialAdLoadCallback() {
//            @Override
//            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
//                mInterstitialAd = interstitialAd;
//                isAdLoaded = true;
//                Log.i("MainActivity", "Ad loaded successfully");
//                if (mInterstitialAd != null) {
//                    mInterstitialAd.show(MainActivity.this);
//                }
//            }
//
//            @Override
//            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
//                Log.d("MainActivity", loadAdError.toString());
//                mInterstitialAd = null;
//            }
//        });
//    }

    private void launchPaywallActivity() {
        // Launch the paywall activity if the user doesn't have the required entitlement
        launcher.launchIfNeeded(REQUIRED_ENTITLEMENT_IDENTIFIER);
    }

    private void checkPrimeStatus(String userEmail) {
        Purchases.getSharedInstance().getCustomerInfo(new ReceiveCustomerInfoCallback() {
            @Override
            public void onReceived(@NonNull CustomerInfo customerInfo) {
                EntitlementInfo entitlement = customerInfo.getEntitlements().get("prime");
                if (entitlement != null && entitlement.isActive()) {
                    isPrimeUser = true;
                    Log.d("RevenueCat", "Prime active for: " + userEmail);
                } else {
                    isPrimeUser = false;
                    Log.d("RevenueCat", "No prime entitlement for: " + userEmail);
                }
            }

            @Override
            public void onError(PurchasesError error) {
                isPrimeUser = false;
                Log.e("RevenueCat", "Error checking entitlement for: " + userEmail);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mInterstitialAd != null) {
            mInterstitialAd.show(MainActivity.this);
        }
    }

    private void updateUI(GoogleSignInAccount account, ImageView profileImageView) {
        if (account != null) {
            Glide.with(this)
                    .load(account.getPhotoUrl())
                    .placeholder(R.drawable.profile)
                    .circleCrop()
                    .into(profileImageView);
        } else {
            Glide.with(this)
                    .load(R.drawable.profile)
                    .circleCrop()
                    .into(profileImageView);
        }
    }

    private void setupCardClicks() {
        cardView1.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, Hanuman_Chalisa.class)));
        cardView2.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, Bajrang_ban.class)));
        cardView3.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, Hanuman_Aarti.class)));
        cardView4.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, Sankat_mochan_path.class)));
        cardView5.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, Mantra.class)));
        cardView6.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, Sundar_kannd.class)));
    }

    @Override
    public void onActivityResult(PaywallResult result) {
        // Retrieve customer info to check entitlement after successful purchase
        Purchases.getSharedInstance().getCustomerInfo(new ReceiveCustomerInfoCallback() {
            @Override
            public void onReceived(@NonNull CustomerInfo customerInfo) {
                // Check if the prime entitlement is active after the purchase
                EntitlementInfo entitlement = customerInfo.getEntitlements().get("prime");
                if (entitlement != null && entitlement.isActive()) {
                    // User has successfully subscribed, handle the successful purchase

                    // Log success
                    Log.d("Paywall", "Payment successful and prime entitlement active!");

                    // Restart the app to apply the changes
                    Intent intent = new Intent(MainActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish(); // Close current activity
                } else {
                    // Handle the case where the entitlement is not active or the payment failed
                    Log.d("Paywall", "Payment failed or prime entitlement is not active.");
                }
            }

            @Override
            public void onError(@NonNull PurchasesError error) {
                // Handle any errors while retrieving the customer info
                Log.e("Paywall", "Error retrieving customer info: " + error.getMessage());
            }
        });
    }
}
