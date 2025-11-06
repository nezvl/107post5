package com.neva107.a107post5

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.neva107.a107post5.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabasePost
    private lateinit var appExecutor: AppExecutor
    private lateinit var adapter: PostAdapter

    private var selectedImageUri: Uri? = null
    private var dialogBinding: DialogAddEditPostBinding? = null
    //2300018005_M. Agung Pratama
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            dialogBinding?.imgPreview?.apply {
                visibility = View.VISIBLE
                setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabasePost.getDatabase(applicationContext)
        appExecutor = AppExecutor()

        setupRecyclerView()
        setupStorySection()
        insertDefaultData()
        observePosts()

        binding.fabAdd.setOnClickListener { showDialog(null) }
    }

    private fun setupRecyclerView() {
        adapter = PostAdapter(mutableListOf(), { post ->
            showDialog(post)
        }, { post ->
            appExecutor.diskIO.execute {
                db.postDao().delete(post)
                appExecutor.mainThread.execute {
                    Toast.makeText(this, "Post '${post.username}' dihapus", Toast.LENGTH_SHORT).show()
                }
            }
        })

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupStorySection() {
        val storyNames = listOf(
            "intan_dwi", "minda_04", "rubi_community", "rizka",
            "ameer_7", "yorsyd", "sinta_life", "akira_chan",
            "mei_arts", "davin_ganteng", "hana_blossom", "zenko"
        )

        val container = binding.storyContainer
        container.removeAllViews()

        for (i in storyNames.indices) {
            val storyView = layoutInflater.inflate(R.layout.item_story, container, false)
            val imgProfile = storyView.findViewById<ImageView>(R.id.imgStory)
            val tvName = storyView.findViewById<TextView>(R.id.tvStoryName)

            val avatarResId = resources.getIdentifier("avatar_${(i % 7) + 1}", "drawable", packageName)
            if (avatarResId != 0) {
                imgProfile.setImageResource(avatarResId)
            } else {
                imgProfile.setImageResource(R.drawable.avatar_1) // fallback
            }

            tvName.text = storyNames[i]

            storyView.setOnClickListener {
                Toast.makeText(this, "Story dari ${storyNames[i]}", Toast.LENGTH_SHORT).show()
            }

            container.addView(storyView)
        }
    }
    private fun insertDefaultData() {
        appExecutor.mainThread.execute {
            val live = db.postDao().getAllPosts()
            if (live.value.isNullOrEmpty()) {
                appExecutor.diskIO.execute {
                    val dao = db.postDao()
                    val defaults = listOf(
                        Post(0, "intan_dwi", "Liburan ke pantai 🌊", "img1"),
                        Post(0, "minda_04", "ingpo trabas bukit simeru️", "img2"),
                        Post(0, "rubi_community", "Alhamdulilah Rejeki", "img3"),
                        Post(0, "rizka", "Mari healing ngab", "img4"),
                        Post(0, "ameer_7", "ingpokan war thunder", "img5"),
                        Post(0, "yorsyd", "Pengen koenigsegg bang", "img6"),
                        Post(0, "sinta_life", "Ngopi sore ☕", "img7")
                    )
                    defaults.forEach { dao.insert(it) }
                }
            }
        }
    }

    private fun observePosts() {
        db.postDao().getAllPosts().observe(this, Observer { list ->
            adapter.updateData(list)
        })
    }

    private fun showDialog(post: Post?) {
        selectedImageUri = null

        dialogBinding = DialogAddEditPostBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding!!.root)
            .create()

        val isEdit = post != null
        dialogBinding!!.dialogTitle.text = if (isEdit) "Edit Post" else "Tambah Post Baru"
        dialogBinding!!.subTitle.text = if (isEdit) "Ubah data postingan" else "Buat posting baru"
        dialogBinding!!.etUsername.setText(post?.username ?: "")
        dialogBinding!!.etCaption.setText(post?.caption ?: "")

        if (isEdit && !post!!.imageUri.isNullOrEmpty()) {
            dialogBinding!!.imgPreview.visibility = View.VISIBLE
            if (post.imageUri.startsWith("content")) {
                dialogBinding!!.imgPreview.setImageURI(Uri.parse(post.imageUri))
            } else {
                val resId = resources.getIdentifier(post.imageUri, "drawable", packageName)
                if (resId != 0) dialogBinding!!.imgPreview.setImageResource(resId)
            }
        } else {
            dialogBinding!!.imgPreview.visibility = View.GONE
        }

        dialogBinding!!.btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        dialogBinding!!.btnSave.setOnClickListener {
            val username = dialogBinding!!.etUsername.text.toString().trim()
            val caption = dialogBinding!!.etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uriString = selectedImageUri?.toString() ?: post?.imageUri ?: "img1"
            val newPost = Post(id = post?.id ?: 0, username = username, caption = caption, imageUri = uriString)

            appExecutor.diskIO.execute {
                val dao = db.postDao()
                if (isEdit) dao.update(newPost) else dao.insert(newPost)
                appExecutor.mainThread.execute {
                    Toast.makeText(this, if (isEdit) "Post diperbarui" else "Post ditambahkan", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}
