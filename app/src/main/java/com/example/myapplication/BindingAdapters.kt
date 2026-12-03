package com.example.myapplication

import android.widget.ImageView
import androidx.databinding.BindingAdapter

@BindingAdapter("imageRes")
fun setImageRes(imageView: ImageView, resId: Int?) {
    if (resId != null && resId != 0) {
        imageView.setImageResource(resId)
    } else {
        imageView.setImageDrawable(null)
    }
}