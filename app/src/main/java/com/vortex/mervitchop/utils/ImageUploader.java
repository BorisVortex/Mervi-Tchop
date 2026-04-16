package com.vortex.mervitchop.utils;

import android.net.Uri;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class ImageUploader {

    public interface UploadCallback {
        void onSuccess(String downloadUrl);

        void onFailure(Exception e);
    }

    public static void uploadImage(Uri imageUri, String path, UploadCallback callback) {
        StorageReference storageRef = FirebaseStorage.getInstance()
                .getReference()
                .child(path + System.currentTimeMillis() + ".jpg");

        storageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot ->
                        storageRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                                .addOnFailureListener(callback::onFailure))
                .addOnFailureListener(callback::onFailure);
    }
}
