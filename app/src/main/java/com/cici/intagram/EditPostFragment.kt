package com.cici.intagram.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.cici.intagram.R
import com.cici.intagram.model.Post
import com.cici.intagram.viewmodel.PostViewModel
import com.google.android.material.textfield.TextInputEditText

class EditPostFragment : DialogFragment() {

    private val viewModel: PostViewModel by activityViewModels()

    private lateinit var etUsername: TextInputEditText
    private lateinit var etCaption: TextInputEditText
    private lateinit var btnSimpan: Button
    private lateinit var btnGantiGambar: Button
    private lateinit var imgPreview: ImageView

    // Simpan post yang sedang diedit
    private var postToEdit: Post? = null

    // Simpan gambar yang dipilih (dari drawable)
    private var selectedImageResId: Int? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_post, null)

        etUsername = view.findViewById(R.id.et_username)
        etCaption = view.findViewById(R.id.et_caption)
        btnSimpan = view.findViewById(R.id.btn_simpan)
        btnGantiGambar = view.findViewById(R.id.btn_tambah_gambar)
        imgPreview = view.findViewById(R.id.img_preview)

        postToEdit = viewModel.editingPost.value

        // Isi form dengan data yang sudah ada
        etUsername.setText(postToEdit?.username)
        etCaption.setText(postToEdit?.caption)
        postToEdit?.let {
            imgPreview.setImageResource(it.postImageResId)
        }

        // Ganti gambar dengan salah satu dari drawable (contoh simulasi)
        btnGantiGambar.setOnClickListener {
            // Misal user bisa pilih antara 3 gambar (contoh sederhana)
            val gambarList = arrayOf("Pantai", "Senang", "Edukasi")

            AlertDialog.Builder(requireContext())
                .setTitle("Pilih Gambar Post")
                .setItems(gambarList) { _, which ->
                    selectedImageResId = when (which) {
                        0 -> R.drawable.post_pantai
                        1 -> R.drawable.post_senang
                        2 -> R.drawable.post_edukasi
                        else -> R.drawable.post_pantai
                    }
                    imgPreview.setImageResource(selectedImageResId!!)
                }
                .show()
        }

        // Tombol Simpan
        btnSimpan.setOnClickListener {
            val newUsername = etUsername.text.toString().trim()
            val newCaption = etCaption.text.toString().trim()

            if (newUsername.isNotEmpty() && newCaption.isNotEmpty()) {
                postToEdit?.let {
                    val updatedPost = it.copy(
                        username = newUsername,
                        caption = newCaption,
                        postImageResId = selectedImageResId ?: it.postImageResId
                    )

                    viewModel.updatePost(updatedPost)
                    Toast.makeText(requireContext(), "Post berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    dismiss()
                }
            } else {
                Toast.makeText(requireContext(), "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                if (newUsername.isEmpty()) etUsername.error = "Username tidak boleh kosong"
                if (newCaption.isEmpty()) etCaption.error = "Caption tidak boleh kosong"
            }
        }

        return AlertDialog.Builder(requireContext())
            .setView(view)
            .create()
    }
}
