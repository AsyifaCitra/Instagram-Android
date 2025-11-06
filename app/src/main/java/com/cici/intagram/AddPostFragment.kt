package com.cici.intagram.ui

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.cici.intagram.R
import com.cici.intagram.viewmodel.PostViewModel
import com.google.android.material.textfield.TextInputEditText

class AddPostFragment : DialogFragment() {

    private val viewModel: PostViewModel by activityViewModels()

    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private lateinit var pickImageLauncher: ActivityResultLauncher<String>

    private var selectedImageUri: Uri? = null

    private lateinit var etUsername: TextInputEditText
    private lateinit var etCaption: TextInputEditText
    private lateinit var btnSimpan: Button
    private lateinit var btnTambahGambar: Button
    private lateinit var imgPreview: ImageView

    private val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("AddPostFragment", "Fragment created")

        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            Log.d("AddPostFragment", "Permission result: $isGranted")
            if (isGranted) {
                launchImagePicker()
            } else {
                Toast.makeText(requireContext(), "Izin galeri ditolak", Toast.LENGTH_SHORT).show()
                Log.e("AddPostFragment", "User denied gallery permission")
            }
        }

        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            Log.d("AddPostFragment", "Image picker result: $uri")
            uri?.let {
                selectedImageUri = it
                imgPreview.visibility = View.VISIBLE
                Glide.with(this).load(it).into(imgPreview)
            } ?: run {
                Log.e("AddPostFragment", "Tidak ada gambar yang dipilih")
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_post, null)

        etUsername = view.findViewById(R.id.et_username)
        etCaption = view.findViewById(R.id.et_caption)
        btnSimpan = view.findViewById(R.id.btn_simpan)
        btnTambahGambar = view.findViewById(R.id.btn_tambah_gambar)
        imgPreview = view.findViewById(R.id.img_preview)

        val builder = AlertDialog.Builder(requireContext())
            .setView(view)

        btnTambahGambar.setOnClickListener {
            checkPermissionAndOpenGallery()
        }

        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isNotEmpty() && caption.isNotEmpty()) {
                if (selectedImageUri != null) {
                    viewModel.addPost(
                        username = username,
                        caption = caption,
                        imageResId = R.drawable.placeholder_image // tampilkan default drawable
                    )
                    Toast.makeText(requireContext(), "Berhasil upload post dengan gambar", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.addPost(
                        username = username,
                        caption = caption,
                        imageResId = R.drawable.post_pantai
                    )
                    Toast.makeText(requireContext(), "Berhasil upload post (tanpa gambar)", Toast.LENGTH_SHORT).show()
                }
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                if (username.isEmpty()) etUsername.error = "Username tidak boleh kosong"
                if (caption.isEmpty()) etCaption.error = "Caption tidak boleh kosong"
            }
        }


        return builder.create()
    }

    private fun checkPermissionAndOpenGallery() {
        Log.d("AddPostFragment", "Cek izin: $permissionToRequest")

        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                permissionToRequest
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.d("AddPostFragment", "Izin sudah diberikan, buka galeri")
                launchImagePicker()
            }

            shouldShowRequestPermissionRationale(permissionToRequest) -> {
                Log.d("AddPostFragment", "Tampilkan alasan izin")
                Toast.makeText(requireContext(), "Izin dibutuhkan untuk memilih gambar", Toast.LENGTH_SHORT).show()
                permissionLauncher.launch(permissionToRequest)
            }

            else -> {
                Log.d("AddPostFragment", "Minta izin ke user")
                permissionLauncher.launch(permissionToRequest)
            }
        }
    }

    private fun launchImagePicker() {
        Log.d("AddPostFragment", "Buka galeri untuk pilih gambar")
        pickImageLauncher.launch("image/*")
    }
}
