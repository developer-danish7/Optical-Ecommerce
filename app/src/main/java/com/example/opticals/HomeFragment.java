package com.example.opticals;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView categoriesRecycler, productsRecycler;
    private List<ProductModel> productList;
    private ProductAdapter productAdapter;
    private ShimmerAdapter shimmerAdapter;
    private FirebaseFirestore db;

    private ViewPager2 bannerSlider;
    private BannerAdapter bannerAdapter;

    private LinearLayout indicatorLayout;


    public HomeFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // ------------------------
        // Initialize views
        // ------------------------
        categoriesRecycler = view.findViewById(R.id.categoriesRecycler);
        productsRecycler = view.findViewById(R.id.productsRecycler);
        bannerSlider = view.findViewById(R.id.bannerSlider);
        indicatorLayout = view.findViewById(R.id.indicatorLayout);

        // ------------------------
        // Setup Categories
        // ------------------------
        List<CategoryModel> categories = new ArrayList<>();
        categories.add(new CategoryModel("Sunglasses", R.drawable.sunglasses, "Trendy Styles"));
        categories.add(new CategoryModel("Frames", R.drawable.ic_frames, "Premium Designs"));
        categories.add(new CategoryModel("Contact Lenses", R.drawable.ic_contact_lenses, "Clear Vision"));

        CategoryAdapter categoryAdapter =
                new CategoryAdapter(getContext(), categories, this::filterByCategory);
        categoriesRecycler.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        categoriesRecycler.setAdapter(categoryAdapter);

        // ------------------------
        // Setup Products
        // ------------------------
        productsRecycler.setLayoutManager(new GridLayoutManager(getContext(), 2));
        int spacing = getResources().getDimensionPixelSize(R.dimen.grid_spacing);
        productsRecycler.addItemDecoration(new GridSpacingItemDecoration(2, spacing, true));

        shimmerAdapter = new ShimmerAdapter();
        productsRecycler.setAdapter(shimmerAdapter);

        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(getContext(), productList);

        db = FirebaseFirestore.getInstance();
        loadAllProducts();

        // ------------------------
        // ✅ Setup Banner Slider
        // ------------------------
        List<Integer> banners = new ArrayList<>();
        banners.add(R.drawable.offer1);
        banners.add(R.drawable.offer2);
        banners.add(R.drawable.offer3);

        bannerAdapter = new BannerAdapter(banners);
        bannerSlider.setAdapter(bannerAdapter);

        // Setup custom eyeglass indicators
        setupIndicators(bannerAdapter.getItemCount());
        setCurrentIndicator(0);

        bannerSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                setCurrentIndicator(position);
            }
        });

        // ------------------------
        // ✅ Setup Footer Clicks
        // ------------------------
        View emailIcon = view.findViewById(R.id.emailIcon);
        View phoneIcon = view.findViewById(R.id.phoneIcon);
        View whatsappIcon = view.findViewById(R.id.whatsappIcon);
        View locationIcon = view.findViewById(R.id.locationIcon);

        // Email
        emailIcon.setOnClickListener(v -> {
            Intent email = new Intent(Intent.ACTION_SENDTO);
            email.setData(Uri.parse("mailto:mohammaddanish7799@gmail.com"));
            startActivity(email);
        });

        // Phone
        phoneIcon.setOnClickListener(v -> {
            Intent call = new Intent(Intent.ACTION_DIAL);
            call.setData(Uri.parse("tel:+917993155363"));
            startActivity(call);
        });

        // WhatsApp
        whatsappIcon.setOnClickListener(v -> {
            String url = "https://wa.me/917993155363";
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(i);
        });

        // Location
        locationIcon.setOnClickListener(v -> {
            String mapUrl = "https://www.google.com/maps/place/AA+vision+care+opticals/@17.4112723,78.4062718,17z/data=!3m1!4b1!4m6!3m5!1s0x3bcb979ccd06d83d:0x6ac74c7ae4d1ce7a!8m2!3d17.4112723!4d78.4088467!16s%2Fg%2F11xkvcky9c?entry=ttu&g_ep=EgoyMDI1MDgxOS4wIKXMDSoASAFQAw%3D%3D";
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapUrl));
            startActivity(mapIntent);
        });

        return view;
    }

    /** Load all products from Firestore */
    private void loadAllProducts() {
        productsRecycler.setAdapter(shimmerAdapter);

        db.collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        ProductModel product = doc.toObject(ProductModel.class);
                        if (product != null) {
                            productList.add(product);
                        }
                    }
                    productsRecycler.setAdapter(productAdapter);
                    productAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    /** Filter products by selected category */
    private void filterByCategory(String category) {
        productsRecycler.setAdapter(shimmerAdapter);

        db.collection("products")
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        ProductModel product = doc.toObject(ProductModel.class);
                        if (product != null) {
                            productList.add(product);
                        }
                    }
                    productsRecycler.setAdapter(productAdapter);
                    productAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // ------------------------
    // ✅ Eyeglass Indicator Logic
    // ------------------------
    private void setupIndicators(int count) {
        indicatorLayout.removeAllViews();

        for (int i = 0; i < count; i++) {
            ImageView imageView = new ImageView(getContext());
            imageView.setImageResource(R.drawable.ic_eyeglass_outline);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(12, 0, 12, 0);
            indicatorLayout.addView(imageView, params);
        }
    }

    private void setCurrentIndicator(int index) {
        int childCount = indicatorLayout.getChildCount();

        for (int i = 0; i < childCount; i++) {
            ImageView imageView = (ImageView) indicatorLayout.getChildAt(i);
            if (i == index) {
                imageView.setImageResource(R.drawable.ic_eyeglass_filled);

                // ✨ Pulse + Fade animation combined
                Animation pulse = AnimationUtils.loadAnimation(getContext(), R.anim.pulse_in);
                Animation fade = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);

                AnimationSet animationSet = new AnimationSet(true);
                animationSet.addAnimation(pulse);
                animationSet.addAnimation(fade);
                animationSet.setFillAfter(true);

                imageView.startAnimation(animationSet);
            } else {
                imageView.setImageResource(R.drawable.ic_eyeglass_outline);
                imageView.clearAnimation();
            }
        }
    }
}
