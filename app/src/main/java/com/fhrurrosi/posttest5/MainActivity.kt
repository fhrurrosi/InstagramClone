package com.fhrurrosi.posttest5

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.fhrurrosi.posttest5.adapter.PostAdapter
import com.fhrurrosi.posttest5.adapter.Story
import com.fhrurrosi.posttest5.adapter.StoryAdapter
import com.fhrurrosi.posttest5.data.Post
import com.fhrurrosi.posttest5.databinding.ActivityMainBinding
import com.fhrurrosi.posttest5.databinding.DialogAddPostBinding
import com.fhrurrosi.posttest5.viewmodel.PostViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postViewModel: PostViewModel
    private lateinit var postAdapter: PostAdapter
    private var selectedImageUri: Uri? = null
    private var editingPost: Post? = null

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openGallery()
        } else {
            Toast.makeText(this, "Permintaan Ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupStories()
        setupRecyclerView()
        setupFab()
        observePosts()
    }

    private fun setupViewModel() {
        postViewModel = ViewModelProvider(this)[PostViewModel::class.java]
    }

    private fun setupStories() {
        val stories = listOf(
            Story("Your Story"),
            Story("Asep"),
            Story("Jamaludin"),
            Story("Tika"),
            Story("Sinta"),
            Story("Cecep")
        )

        val storyAdapter = StoryAdapter(stories)
        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = storyAdapter
        }
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onEditClick = { post ->
                editingPost = post
                showAddPostDialog(post)
            },
            onDeleteClick = { post ->
                showDeleteConfirmation(post)
            }
        )

        binding.rvPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun setupFab() {
        binding.fabAddPost.setOnClickListener {
            editingPost = null
            showAddPostDialog(null)
        }
    }

    private fun observePosts() {
        postViewModel.allPosts.observe(this) { posts ->
            postAdapter.submitList(posts)
        }
    }

    private fun showAddPostDialog(post: Post?) {
        val dialogBinding = DialogAddPostBinding.inflate(layoutInflater)

        // Pre-fill data if editing
        post?.let {
            dialogBinding.etUsername.setText(it.username)
            dialogBinding.etCaption.setText(it.caption)
            selectedImageUri = Uri.parse(it.imageUri)
            dialogBinding.tvSelectedImage.text = "Image selected"
        }

        dialogBinding.btnSelectImage.setOnClickListener {
            checkPermissionAndOpenGallery()
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (post == null) "New Post" else "Update Post")
            .setView(dialogBinding.root)
            .setPositiveButton(if (post == null) "Post" else "Update") { _, _ ->
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (validateInput(username, caption)) {
                    if (post == null) {
                        // Create new post
                        val newPost = Post(
                            username = username,
                            imageUri = selectedImageUri.toString(),
                            caption = caption
                        )
                        postViewModel.insert(newPost)
                        Toast.makeText(this, "Postingan dibuat", Toast.LENGTH_SHORT).show()
                    } else {
                        // Update existing post
                        val updatedPost = post.copy(
                            username = username,
                            imageUri = selectedImageUri.toString(),
                            caption = caption
                        )
                        postViewModel.update(updatedPost)
                        Toast.makeText(this, "Postingan Diperbarui!", Toast.LENGTH_SHORT).show()
                    }
                    selectedImageUri = null
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                selectedImageUri = null
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun validateInput(username: String, caption: String): Boolean {
        if (username.isEmpty()) {
            Toast.makeText(this, "Username tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return false
        }
        if (caption.isEmpty()) {
            Toast.makeText(this, "Caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return false
        }
        if (selectedImageUri == null) {
            Toast.makeText(this, "Silahkan Pilih Gambar", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun showDeleteConfirmation(post: Post) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Post")
            .setMessage("Yakin Mau Hapus")
            .setPositiveButton("Hapus") { _, _ ->
                postViewModel.delete(post)
                Toast.makeText(this, "Postingan Di Hapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkPermissionAndOpenGallery() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED -> {
                openGallery()
            }
            else -> {
                permissionLauncher.launch(permission)
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        galleryLauncher.launch(intent)
    }
}